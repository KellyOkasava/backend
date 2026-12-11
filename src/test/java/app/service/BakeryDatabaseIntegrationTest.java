package app.service;

import app.dto.OrderResponse;
import app.dto.PurchaseResponse;
import app.model.Bun;
import app.model.Buyer;
import app.model.BuyerStatus;
import app.repository.BunRepository;
import app.repository.BuyerRepository;
import app.repository.OrderRepository;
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

    @BeforeAll
    void resetDatabase() {
        flyway.clean();
        flyway.migrate();
    }

    @Test
    @Transactional
    @DisplayName("Flyway применяет V1 и V2, сохраняя начальные данные и новые колонки")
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
    @DisplayName("Транзакция buyBuns полностью откатывается при ошибке и не оставляет частичных изменений в БД")
    void shouldRollbackTransactionOnPurchaseError() {
        Buyer buyer = bakeryService.createBuyer(BuyerStatus.STANDART, 100, null);
        Bun bun1 = bakeryService.createBun(80, "Плюшка 1");
        Bun bun2 = bakeryService.createBun(80, "Плюшка 2");

        long ordersBefore = orderRepository.count();
        long bunsBefore = bunRepository.count();

        assertThrows(IllegalArgumentException.class, () -> bakeryService.buyBuns(buyer.getId(), null, 5));

        assertEquals(100, bakeryService.getBuyerById(buyer.getId()).getWallet());
        assertEquals(ordersBefore, orderRepository.count());
        assertEquals(bunsBefore, bunRepository.count());

        bakeryService.deleteBun(bun1.getId());
        bakeryService.deleteBun(bun2.getId());
        bakeryService.deleteBuyer(buyer.getId(), "secret-admin-token");
    }

    @Test
    @Transactional
    @DisplayName("Загрузка списка из 35 покупателей со связанными заказами выполняется без проблемы N+1")
    void shouldLoadBuyersWithOrdersWithoutNPlusOne() {
        IntStream.range(0, 35).forEach(i -> {
            Buyer b = bakeryService.createBuyer(BuyerStatus.STANDART, 500, null);
            Bun bun = bakeryService.createBun(50, "Булочка #" + i);
            PurchaseResponse purchase = bakeryService.buyBuns(b.getId(), bun.getId(), null);
            assertEquals(1, purchase.boughtCount());
        });

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        var result = bakeryService.getAllBuyersWithOrders();

        assertEquals(38, result.size());
        long queryCount = stats.getPrepareStatementCount();
        assertEquals(1L, queryCount);
    }
}