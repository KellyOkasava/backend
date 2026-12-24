package app.service;

import app.dto.OrderResponse;
import app.dto.PurchaseResponse;
import app.model.Bun;
import app.model.Buyer;
import app.model.BuyerStatus;
import app.model.Order;
import app.repository.BunRepository;
import app.repository.BuyerRepository;
import app.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class BakeryServiceTest {

    private static final String ADMIN_TOKEN = "secret-admin-token";

    private BakeryService service;

    private Map<Integer, Bun> bunsStore;
    private Map<Integer, Buyer> buyersStore;
    private Map<Integer, Order> ordersStore;
    private AtomicInteger bunSeq;
    private AtomicInteger buyerSeq;
    private AtomicInteger orderSeq;

    @BeforeEach
    void setUp() {
        bunsStore = new LinkedHashMap<>();
        buyersStore = new LinkedHashMap<>();
        ordersStore = new LinkedHashMap<>();
        bunSeq = new AtomicInteger(1);
        buyerSeq = new AtomicInteger(1);
        orderSeq = new AtomicInteger(1);

        BunRepository bunRepository = createProxy(BunRepository.class, (proxy, method, args) -> switch (method.getName()) {
            case "save" -> {
                Bun b = (Bun) args[0];
                if (b.getId() == null) b.setId(bunSeq.getAndIncrement());
                bunsStore.put(b.getId(), b);
                yield b;
            }
            case "findById" -> Optional.ofNullable(bunsStore.get((Integer) args[0]));
            case "findAllByOrderByIdAsc" -> new ArrayList<>(bunsStore.values());
            case "count" -> (long) bunsStore.size();
            case "delete" -> {
                bunsStore.remove(((Bun) args[0]).getId());
                yield null;
            }
            default -> defaultResult(method);
        });

        BuyerRepository buyerRepository = createProxy(BuyerRepository.class, (proxy, method, args) -> switch (method.getName()) {
            case "save" -> {
                Buyer b = (Buyer) args[0];
                if (b.getId() == null) b.setId(buyerSeq.getAndIncrement());
                buyersStore.put(b.getId(), b);
                yield b;
            }
            case "findById", "findByIdForUpdate" -> Optional.ofNullable(buyersStore.get((Integer) args[0]));
            case "findAllByOrderByIdAsc", "findAllWithOrders" -> new ArrayList<>(buyersStore.values());
            case "delete" -> {
                buyersStore.remove(((Buyer) args[0]).getId());
                yield null;
            }
            default -> defaultResult(method);
        });

        OrderRepository orderRepository = createProxy(OrderRepository.class, (proxy, method, args) -> switch (method.getName()) {
            case "save" -> {
                Order o = (Order) args[0];
                if (o.getId() == null) o.setId(orderSeq.getAndIncrement());
                ordersStore.put(o.getId(), o);
                yield o;
            }
            case "findById", "findByIdWithDetails" -> Optional.ofNullable(ordersStore.get((Integer) args[0]));
            case "findAllWithDetails" -> new ArrayList<>(ordersStore.values());
            case "findAllByBuyerIdWithDetails" -> {
                int id = (Integer) args[0];
                yield ordersStore.values().stream().filter(o -> o.getBuyer().getId() == id).toList();
            }
            case "existsByBuyerId" -> {
                int id = (Integer) args[0];
                yield ordersStore.values().stream().anyMatch(o -> o.getBuyer().getId() == id);
            }
            case "existsByBunId" -> {
                int id = (Integer) args[0];
                yield ordersStore.values().stream().anyMatch(o -> o.getBun() != null && o.getBun().getId() == id);
            }
            case "delete" -> {
                ordersStore.remove(((Order) args[0]).getId());
                yield null;
            }
            default -> defaultResult(method);
        });

        service = new BakeryService(bunRepository, buyerRepository, orderRepository, ADMIN_TOKEN);

        service.createBun(67, "Булочка с корицей");
        service.createBun(67, "Булочка с маком");
        service.createBun(75, "Круассан сливочный");
        service.createBuyer(BuyerStatus.STANDART, 200, null);
        service.createBuyer(BuyerStatus.VIP, 500, ADMIN_TOKEN);
        service.createBuyer(BuyerStatus.ADMIN, 0, ADMIN_TOKEN);
    }

    @SuppressWarnings("unchecked")
    private <T> T createProxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    private Object defaultResult(Method method) {
        return switch (method.getName()) {
            case "equals" -> false;
            case "hashCode" -> 0;
            case "toString" -> "RepoProxy";
            default -> null;
        };
    }

    @Nested
    @DisplayName("CRUD булочек")
    class BunOperationsTests {

        @Test
        @DisplayName("Начальное состояние склада содержит 3 булочки с корректными ценами")
        void shouldReturnDefaultBuns() {
            Map<String, Object> info = service.getAllBunsInfo();
            assertEquals(3, info.get("stockCount"));

            @SuppressWarnings("unchecked")
            List<Bun> buns = (List<Bun>) info.get("buns");
            assertEquals(3, buns.size());
            assertEquals(67, buns.get(0).getPrice());
            assertEquals(67, buns.get(1).getPrice());
            assertEquals(75, buns.get(2).getPrice());
        }

        @Test
        @DisplayName("Создание булочки увеличивает остаток и присваивает следующий ID")
        void shouldCreateBunAndUpdateState() {
            Bun created = service.createBun(120, "Эклер");

            assertEquals(4, created.getId());
            assertEquals(120, created.getPrice());
            assertEquals("Эклер", created.getName());
            assertEquals(4, service.getAllBunsInfo().get("stockCount"));
        }

        @Test
        @DisplayName("Ошибка при создании булочки с нулевой или отрицательной ценой")
        void shouldFailWhenCreatingBunWithInvalidPrice() {
            assertThrows(IllegalArgumentException.class, () -> service.createBun(0));
            assertThrows(IllegalArgumentException.class, () -> service.createBun(-15));
            assertEquals(3, service.getAllBunsInfo().get("stockCount"));
        }

        @Test
        @DisplayName("Обновление цены существующей булочки меняет её состояние")
        void shouldUpdateBunPrice() {
            Bun updated = service.updateBunPrice(1, 99);

            assertEquals(99, updated.getPrice());
            assertEquals(99, service.getBunById(1).getPrice());
        }

        @Test
        @DisplayName("Ошибка при обновлении цены на некорректную или несуществующей булочки")
        void shouldFailUpdatingBunWithInvalidData() {
            assertThrows(IllegalArgumentException.class, () -> service.updateBunPrice(1, 0));
            assertThrows(IllegalArgumentException.class, () -> service.updateBunPrice(1, -5));
            assertThrows(NoSuchElementException.class, () -> service.updateBunPrice(999, 50));
        }

        @Test
        @DisplayName("Удаление булочки уменьшает остаток на складе")
        void shouldDeleteBun() {
            service.deleteBun(2);

            assertEquals(2, service.getAllBunsInfo().get("stockCount"));
            assertThrows(NoSuchElementException.class, () -> service.getBunById(2));
        }

        @Test
        @DisplayName("Запрет удаления булочки, на которую ссылается заказ")
        void shouldForbidDeletingBunWithActiveOrder() {
            service.createOrder(1, 1, "Резерв");
            assertThrows(IllegalArgumentException.class, () -> service.deleteBun(1));
        }
    }

    @Nested
    @DisplayName("Проверка авторизации администратора по токену")
    class AdminAccessTests {

        @Test
        @DisplayName("Доступ разрешен при валидном токене администратора")
        void shouldAllowValidAdminToken() {
            assertDoesNotThrow(() -> service.checkAdminAccess(ADMIN_TOKEN));
        }

        @Test
        @DisplayName("Доступ запрещен при отсутствии или неверном токене")
        void shouldDenyInvalidOrMissingToken() {
            assertThrows(SecurityException.class, () -> service.checkAdminAccess(null));
            assertThrows(SecurityException.class, () -> service.checkAdminAccess(""));
            assertThrows(SecurityException.class, () -> service.checkAdminAccess("wrong-token"));
        }
    }

    @Nested
    @DisplayName("CRUD покупателей, фильтрация и защита статусов")
    class BuyerOperationsTests {

        @Test
        @DisplayName("Создание покупателя с null статусом назначает STANDART")
        void shouldDefaultStatusToStandartWhenNull() {
            Buyer b1 = service.createBuyer(null, 100, null);

            assertEquals(BuyerStatus.STANDART, b1.getStatus());
            assertEquals(4, service.getAllBuyers().size());
        }

        @Test
        @DisplayName("Фильтрация списка покупателей по статусу возвращает только целевую группу")
        void shouldFilterBuyersByStatus() {
            List<Buyer> vips = service.getBuyersByStatus(BuyerStatus.VIP);
            assertEquals(1, vips.size());
            assertEquals(BuyerStatus.VIP, vips.get(0).getStatus());

            List<Buyer> admins = service.getBuyersByStatus(BuyerStatus.ADMIN);
            assertEquals(1, admins.size());
            assertEquals(BuyerStatus.ADMIN, admins.get(0).getStatus());
        }

        @Test
        @DisplayName("Запрет создания VIP или ADMIN без токена администратора")
        void shouldForbidSelfAssigningPrivilegedStatuses() {
            assertThrows(SecurityException.class, () -> service.createBuyer(BuyerStatus.ADMIN, 100, null));
            assertThrows(SecurityException.class, () -> service.createBuyer(BuyerStatus.VIP, 100, "wrong"));

            Buyer vip = service.createBuyer(BuyerStatus.VIP, 500, ADMIN_TOKEN);
            assertEquals(BuyerStatus.VIP, vip.getStatus());
        }

        @Test
        @DisplayName("Изменение баланса и статуса покупателя требует валидный токен администратора")
        void shouldUpdateBuyerFieldsWithProperAccessControl() {
            assertThrows(SecurityException.class, () -> service.updateBuyer(1, null, 400, null));
            assertThrows(SecurityException.class, () -> service.updateBuyer(1, BuyerStatus.VIP, 400, null));

            Buyer updatedWalletOnly = service.updateBuyer(1, null, 400, ADMIN_TOKEN);
            assertEquals(BuyerStatus.STANDART, updatedWalletOnly.getStatus());
            assertEquals(400, updatedWalletOnly.getWallet());

            Buyer promoted = service.updateBuyer(1, BuyerStatus.VIP, 350, ADMIN_TOKEN);
            assertEquals(BuyerStatus.VIP, promoted.getStatus());
            assertEquals(350, promoted.getWallet());
        }

        @Test
        @DisplayName("Удаление обычного покупателя админом работает, а удаление ADMIN или покупателя с заказами запрещено")
        void shouldEnforceBuyerDeletionIntegrity() {
            assertThrows(SecurityException.class, () -> service.deleteBuyer(1, null));
            assertThrows(IllegalArgumentException.class, () -> service.deleteBuyer(3, ADMIN_TOKEN));

            service.buyBuns(1, 3, null);
            assertThrows(IllegalArgumentException.class, () -> service.deleteBuyer(1, ADMIN_TOKEN));

            service.deleteBuyer(2, ADMIN_TOKEN);
            assertEquals(2, service.getAllBuyers().size());
        }
    }

    @Nested
    @DisplayName("Управление связанными заказами (Order)")
    class OrderOperationsTests {

        @Test
        @DisplayName("Создание, перенос заказа между покупателями и изменение комментария корректно учитывают балансы")
        void shouldCreateAndUpdateOrder() {
            OrderResponse created = service.createOrder(1, 3, "К утреннему кофе");

            assertEquals(1, created.buyerId());
            assertEquals(3, created.bunId());
            assertEquals(75, created.totalPaid());
            assertEquals(125, service.getBuyerById(1).getWallet());

            OrderResponse updated = service.updateOrder(created.id(), 2, 1, "Передано VIP клиенту");
            assertEquals(2, updated.buyerId());
            assertEquals(1, updated.bunId());
            assertEquals(54, updated.totalPaid());
            assertEquals("Передано VIP клиенту", updated.comment());
            assertEquals(200, service.getBuyerById(1).getWallet());
            assertEquals(446, service.getBuyerById(2).getWallet());

            service.updateBunPrice(1, 150);
            OrderResponse commentOnly = service.updateOrder(created.id(), null, null, "Обновленный комментарий");
            assertEquals("Обновленный комментарий", commentOnly.comment());
            assertEquals(54, commentOnly.totalPaid());
            assertEquals(446, service.getBuyerById(2).getWallet());
        }

        @Test
        @DisplayName("Ошибка при создании заказа для несуществующего покупателя или булочки")
        void shouldFailOrderCreationForMissingEntities() {
            assertThrows(NoSuchElementException.class, () -> service.createOrder(999, 1, null));
            assertThrows(NoSuchElementException.class, () -> service.createOrder(1, 999, null));
        }
    }

    @Nested
    @DisplayName("Бизнес-логика покупки булочек (buyBuns)")
    class PurchaseTests {

        @Test
        @DisplayName("Успешная покупка конкретной булочки по bunId создает заказ и списывает баланс")
        void shouldBuySpecificBunByStandartBuyer() {
            PurchaseResponse response = service.buyBuns(1, 3, null);

            assertEquals(1, response.boughtCount());
            assertEquals(75, response.totalPrice());
            assertEquals(125, response.remainingWallet());
            assertEquals(2, response.remainingStock());
            assertEquals(1, response.createdOrderIds().size());

            assertEquals(125, service.getBuyerById(1).getWallet());
            assertThrows(NoSuchElementException.class, () -> service.getBunById(3));
        }

        @Test
        @DisplayName("Успешная покупка нескольких булочек VIP-клиентом со скидкой 20% и округлением вверх")
        void shouldApplyVipDiscountWithCeilingRounding() {
            PurchaseResponse response = service.buyBuns(2, null, 2);

            assertEquals(2, response.boughtCount());
            assertEquals(108, response.totalPrice());
            assertEquals(392, response.remainingWallet());
            assertEquals(1, response.remainingStock());
            assertEquals(2, response.createdOrderIds().size());
        }

        @Test
        @DisplayName("VIP-клиент не может получить булочку за 1 рубль бесплатно")
        void shouldNotAllowVipToGetOneRubleBunForFree() {
            Bun cheapBun = service.createBun(1);

            PurchaseResponse response = service.buyBuns(2, cheapBun.getId(), null);

            assertEquals(1, response.totalPrice());
            assertEquals(499, response.remainingWallet());
        }

        @Test
        @DisplayName("Покупка без bunId и без quantity покупает 1 булочку по умолчанию")
        void shouldBuyOneBunWhenBothBunIdAndQuantityAreNull() {
            PurchaseResponse response = service.buyBuns(1, null, null);

            assertEquals(1, response.boughtCount());
            assertEquals(67, response.totalPrice());
            assertEquals(133, response.remainingWallet());
            assertEquals(2, response.remainingStock());
        }

        @Test
        @DisplayName("Граничный случай: STANDART покупает ровно 5 булочек за раз")
        void shouldAllowStandartBuyerToBuyExactlyFiveBuns() {
            service.createBun(10);
            service.createBun(10);
            service.updateBuyer(1, null, 1000, ADMIN_TOKEN);

            PurchaseResponse response = service.buyBuns(1, null, 5);

            assertEquals(5, response.boughtCount());
            assertEquals(0, response.remainingStock());
        }

        @Test
        @DisplayName("Граничный случай: покупка на весь остаток кошелька")
        void shouldAllowPurchaseWhenWalletEqualsTotalPrice() {
            service.updateBuyer(1, null, 75, ADMIN_TOKEN);

            PurchaseResponse response = service.buyBuns(1, 3, null);

            assertEquals(0, response.remainingWallet());
            assertEquals(0, service.getBuyerById(1).getWallet());
        }

        @Test
        @DisplayName("Ошибка: администратор не может покупать булочки")
        void shouldForbidAdminFromBuying() {
            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(3, 1, null));
            assertEquals(3, service.getAllBunsInfo().get("stockCount"));
        }

        @Test
        @DisplayName("Ошибка: STANDART не может купить больше 5 булочек за раз")
        void shouldForbidStandartFromBuyingMoreThanFiveBuns() {
            java.util.stream.IntStream.range(0, 5).forEach(i -> service.createBun(10));
            service.updateBuyer(1, null, 1000, ADMIN_TOKEN);

            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, null, 6));
            assertEquals(8, service.getAllBunsInfo().get("stockCount"));
        }

        @Test
        @DisplayName("Ошибка: количество булочек не положительное")
        void shouldFailWhenQuantityIsZeroOrNegativeEvenWithBunId() {
            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, null, 0));
            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, null, -2));
            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, 1, -10));
            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, 1, 0));
            assertEquals(3, service.getAllBunsInfo().get("stockCount"));
        }

        @Test
        @DisplayName("Ошибка: переполнение int при покупке двух булочек по 1,5 миллиарда рублей")
        void shouldPreventIntegerOverflowWhenBuyingExpensiveBuns() {
            service.deleteBun(1);
            service.deleteBun(2);
            service.deleteBun(3);
            service.createBun(1_500_000_000);
            service.createBun(1_500_000_000);

            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, null, 2));
            assertEquals(200, service.getBuyerById(1).getWallet());
            assertEquals(2, service.getAllBunsInfo().get("stockCount"));
        }

        @Test
        @DisplayName("Ошибка: на складе меньше булочек, чем запрошено")
        void shouldFailWhenNotEnoughStock() {
            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(2, null, 4));
            assertEquals(3, service.getAllBunsInfo().get("stockCount"));
            assertEquals(500, service.getBuyerById(2).getWallet());
        }

        @Test
        @DisplayName("Ошибка: недостаточно средств на счете")
        void shouldFailWhenInsufficientFundsAndKeepStateIntact() {
            service.updateBuyer(1, null, 50, ADMIN_TOKEN);

            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, 1, null));
            assertEquals(50, service.getBuyerById(1).getWallet());
            assertEquals(3, service.getAllBunsInfo().get("stockCount"));
        }

        @Test
        @DisplayName("Ошибка: несуществующий покупатель или несуществующая булочка")
        void shouldFailWhenBuyerOrBunNotFound() {
            assertThrows(NoSuchElementException.class, () -> service.buyBuns(999, 1, null));
            assertThrows(NoSuchElementException.class, () -> service.buyBuns(1, 999, null));
        }
    }
}