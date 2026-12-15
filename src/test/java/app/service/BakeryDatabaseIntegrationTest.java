package app.service;

import app.dto.OrderResponse;
import app.dto.PurchaseResponse;
import app.model.Bun;
import app.model.Buyer;
import app.model.BuyerStatus;
import app.repository.BunRepository;
import app.repository.BuyerRepository;
import app.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.flywaydb.core.Flyway;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BakeryDatabaseIntegrationTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private BakeryService bakeryService;

    @Autowired
    private BunRepository bunRepository;

    @Autowired
    private BuyerRepository buyerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private EntityManager entityManager;

    @BeforeAll
    void resetDatabase() {
        flyway.clean();
        flyway.migrate();
    }

    @Test
    @Transactional
    @DisplayName("Flyway применяет V1, V2 и V3, сохраняя начальные данные и новые колонки")
    void shouldApplyFlywayMigrationsWithInitialData() {
        List<Bun> buns = bunRepository.findAllByOrderByIdAsc();
        List<Buyer> buyers = buyerRepository.findAllByOrderByIdAsc();

        assertEquals(3, buns.size());
        assertEquals("Булочка с корицей", buns.get(0).getName());
        assertEquals(3, buyers.size());
    }

    @Test
    @Transactional
    @DisplayName("Сохранение связанных объектов Buyer, Bun и Order в PostgreSQL и защита целостности")
    void shouldPersistRelatedEntitiesAndEnforceIntegrity() {
        Buyer buyer = bakeryService.createBuyer(BuyerStatus.STANDART, 500, null);
        Bun bun = bakeryService.createBun(120, "Бриошь");

        OrderResponse order = bakeryService.createOrder(buyer.getId(), bun.getId(), "Срочный заказ");

        assertNotNull(order.id());
        assertEquals(buyer.getId(), order.buyerId());
        assertEquals(bun.getId(), order.bunId());
        assertEquals(380, bakeryService.getBuyerById(buyer.getId()).getWallet());

        assertThrows(IllegalArgumentException.class, () -> bakeryService.deleteBuyer(buyer.getId(), "secret-admin-token"));
        assertThrows(IllegalArgumentException.class, () -> bakeryService.deleteBun(bun.getId()));
    }

    @Test
    @Transactional
    @DisplayName("Запрет повторного резерва, контроль баланса при PUT заказа и точная сумма VIP-покупки")
    void shouldEnforceReservationAndOrderUpdateConstraints() {
        Buyer buyer1 = bakeryService.createBuyer(BuyerStatus.STANDART, 300, null);
        Buyer buyer2 = bakeryService.createBuyer(BuyerStatus.STANDART, 300, null);
        Buyer poorBuyer = bakeryService.createBuyer(BuyerStatus.STANDART, 0, null);
        Bun bun = bakeryService.createBun(67, "Тестовая");
        Bun expensiveBun = bakeryService.createBun(5000, "Дорогая");

        OrderResponse created = bakeryService.createOrder(buyer1.getId(), bun.getId(), "Первый резерв");
        assertThrows(IllegalArgumentException.class, () -> bakeryService.createOrder(buyer2.getId(), bun.getId(), "Второй резерв"));
        assertThrows(IllegalArgumentException.class, () -> bakeryService.updateOrder(created.id(), poorBuyer.getId(), expensiveBun.getId(), null));

        bakeryService.deleteOrder(created.id(), "secret-admin-token");
        bunRepository.findAllByOrderByIdAsc().forEach(b -> bakeryService.deleteBun(b.getId()));

        Buyer vip = bakeryService.createBuyer(BuyerStatus.VIP, 100, "secret-admin-token");
        IntStream.range(0, 5).forEach(i -> bakeryService.createBun(1, "Копеечная #" + i));

        PurchaseResponse purchase = bakeryService.buyBuns(vip.getId(), null, 5);
        assertEquals(4, purchase.totalPrice());
        assertEquals(96, bakeryService.getBuyerById(vip.getId()).getWallet());

        int ordersPaidSum = purchase.createdOrderIds().stream()
                .mapToInt(id -> bakeryService.getOrderById(id).totalPaid())
                .sum();
        assertEquals(4, ordersPaidSum);
    }

    @Test
    @DisplayName("Транзакция buyBuns откатывает списание средств при ошибке после изменения баланса в БД")
    void shouldRollbackTransactionOnPurchaseError() {
        Buyer holder = bakeryService.createBuyer(BuyerStatus.STANDART, 200, null);
        Buyer buyer = bakeryService.createBuyer(BuyerStatus.STANDART, 200, null);
        Bun reservedBun = bakeryService.createBun(80, "Зарезервированная плюшка");

        OrderResponse reservation = bakeryService.createOrder(holder.getId(), reservedBun.getId(), "Резерв");
        long ordersBefore = orderRepository.count();

        assertThrows(IllegalArgumentException.class, () -> bakeryService.buyBuns(buyer.getId(), reservedBun.getId(), null));

        assertEquals(200, bakeryService.getBuyerById(buyer.getId()).getWallet());
        assertEquals(ordersBefore, orderRepository.count());

        bakeryService.deleteOrder(reservation.id(), "secret-admin-token");
        bakeryService.deleteBun(reservedBun.getId());
        bakeryService.deleteBuyer(holder.getId(), "secret-admin-token");
        bakeryService.deleteBuyer(buyer.getId(), "secret-admin-token");
    }

    @Test
    @Transactional
    @DisplayName("Загрузка списка из 35 покупателей со связанными заказами и булочками выполняется без проблемы N+1")
    void shouldLoadBuyersWithOrdersWithoutNPlusOne() {
        IntStream.range(0, 35).forEach(i -> {
            Buyer b = bakeryService.createBuyer(BuyerStatus.STANDART, 500, null);
            Bun bun = bakeryService.createBun(50, "Булочка #" + i);
            OrderResponse order = bakeryService.createOrder(b.getId(), bun.getId(), "Заказ #" + i);
            assertNotNull(order.bunId());
        });

        entityManager.flush();
        entityManager.clear();

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        var result = bakeryService.getAllBuyersWithOrders();

        assertEquals(38, result.size());
        long queryCount = stats.getPrepareStatementCount();
        assertEquals(1L, queryCount);
    }
}