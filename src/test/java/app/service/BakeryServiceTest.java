package app.service;

import app.dto.PurchaseResponse;
import app.model.Bun;
import app.model.Buyer;
import app.repository.InMemoryBunRepository;
import app.repository.InMemoryBuyerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class BakeryServiceTest {

    private BakeryService service;

    @BeforeEach
    void setUp() {
        service = new BakeryService(
                new InMemoryBunRepository(),
                new InMemoryBuyerRepository()
        );
        service.initDefaultData();
    }

    @Nested
    @DisplayName("Инициализация и CRUD булочек")
    class BunOperationsTests {

        @Test
        @DisplayName("Начальное состояние склада содержит 3 булочки с корректными ценами")
        void shouldInitializeDefaultBuns() {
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
            Bun created = service.createBun(120);

            assertEquals(4, created.getId());
            assertEquals(120, created.getPrice());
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
        @DisplayName("Ошибка при удалении несуществующей булочки")
        void shouldFailDeletingNonExistentBun() {
            assertThrows(NoSuchElementException.class, () -> service.deleteBun(999));
        }
    }

    @Nested
    @DisplayName("Проверка прав администратора")
    class AdminAccessTests {

        @Test
        @DisplayName("Доступ разрешен только при валидном ID администратора")
        void shouldAllowValidAdmin() {
            assertDoesNotThrow(() -> service.checkAdminAccess(3));
        }

        @Test
        @DisplayName("Доступ запрещен при отсутствии adminId (null)")
        void shouldDenyNullAdminId() {
            assertThrows(IllegalArgumentException.class, () -> service.checkAdminAccess(null));
        }

        @Test
        @DisplayName("Доступ запрещен для обычного и VIP покупателя")
        void shouldDenyNonAdminBuyers() {
            assertThrows(IllegalArgumentException.class, () -> service.checkAdminAccess(1));
            assertThrows(IllegalArgumentException.class, () -> service.checkAdminAccess(2));
        }

        @Test
        @DisplayName("Ошибка NoSuchElementException, если adminId не найден")
        void shouldThrowNotFoundWhenAdminIdDoesNotExist() {
            assertThrows(NoSuchElementException.class, () -> service.checkAdminAccess(999));
        }
    }

    @Nested
    @DisplayName("CRUD покупателей и защита статусов")
    class BuyerOperationsTests {

        @Test
        @DisplayName("Создание покупателя с пустым статусом назначает статус standart")
        void shouldDefaultStatusToStandartWhenBlankOrNull() {
            Buyer b1 = service.createBuyer(null, 100, null);
            Buyer b2 = service.createBuyer("   ", 50, null);

            assertEquals("standart", b1.getStatus());
            assertEquals("standart", b2.getStatus());
            assertEquals(5, service.getAllBuyers().size());
        }

        @Test
        @DisplayName("Запрет создания VIP или admin без прав администратора и запрет невалидного статуса")
        void shouldForbidSelfAssigningPrivilegedOrInvalidStatuses() {
            assertThrows(IllegalArgumentException.class, () -> service.createBuyer("admin", 100, null));
            assertThrows(IllegalArgumentException.class, () -> service.createBuyer("VIP", 100, 1));
            assertThrows(IllegalArgumentException.class, () -> service.createBuyer("hacker", 100, 3));

            Buyer vip = service.createBuyer("VIP", 500, 3);
            assertEquals("VIP", vip.getStatus());
        }

        @Test
        @DisplayName("Создание покупателя с нулевым балансом разрешено, с отрицательным — ошибка")
        void shouldValidateBuyerWalletOnCreate() {
            Buyer zeroWalletBuyer = service.createBuyer("standart", 0, null);
            assertEquals(0, zeroWalletBuyer.getWallet());

            assertThrows(IllegalArgumentException.class, () -> service.createBuyer("standart", -1, null));
        }

        @Test
        @DisplayName("Пополнение баланса доступно без adminId, а смена статуса требует прав админа")
        void shouldUpdateBuyerFieldsWithProperAccessControl() {
            Buyer updatedWalletOnly = service.updateBuyer(1, null, 400, null);
            assertEquals("standart", updatedWalletOnly.getStatus());
            assertEquals(400, updatedWalletOnly.getWallet());

            assertThrows(IllegalArgumentException.class, () -> service.updateBuyer(1, "VIP", 400, null));

            Buyer promoted = service.updateBuyer(1, "VIP", 350, 3);
            assertEquals("VIP", promoted.getStatus());
            assertEquals(350, promoted.getWallet());
        }

        @Test
        @DisplayName("Ошибка при обновлении несуществующего покупателя или отрицательном кошельке")
        void shouldFailInvalidBuyerUpdate() {
            assertThrows(IllegalArgumentException.class, () -> service.updateBuyer(1, null, -10, null));
            assertThrows(NoSuchElementException.class, () -> service.updateBuyer(999, null, 100, null));
        }

        @Test
        @DisplayName("Удаление покупателя убирает его из хранилища")
        void shouldDeleteBuyer() {
            service.deleteBuyer(1);
            assertEquals(2, service.getAllBuyers().size());
            assertThrows(NoSuchElementException.class, () -> service.getBuyerById(1));
            assertThrows(NoSuchElementException.class, () -> service.deleteBuyer(1));
        }
    }

    @Nested
    @DisplayName("Бизнес-логика покупки булочек (buyBuns)")
    class PurchaseTests {

        @Test
        @DisplayName("Успешная покупка конкретной булочки по bunId обычным покупателем")
        void shouldBuySpecificBunByStandartBuyer() {
            PurchaseResponse response = service.buyBuns(1, 3, null);

            assertEquals(1, response.boughtCount());
            assertEquals(75, response.totalPrice());
            assertEquals(125, response.remainingWallet());
            assertEquals(2, response.remainingStock());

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
        }

        @Test
        @DisplayName("VIP-клиент не может получить булочку за 1 рубль бесплатно (цена остается 1 рубль)")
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
        @DisplayName("Граничный случай: standart покупает ровно 5 булочек за раз (максимальный лимит)")
        void shouldAllowStandartBuyerToBuyExactlyFiveBuns() {
            service.createBun(10);
            service.createBun(10);
            service.updateBuyer(1, null, 1000, null);

            PurchaseResponse response = service.buyBuns(1, null, 5);

            assertEquals(5, response.boughtCount());
            assertEquals(0, response.remainingStock());
        }

        @Test
        @DisplayName("Граничный случай: покупка на весь остаток кошелька (remainingWallet == 0)")
        void shouldAllowPurchaseWhenWalletEqualsTotalPrice() {
            service.updateBuyer(1, null, 75, null);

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
        @DisplayName("Ошибка: standart не может купить больше 5 булочек за раз")
        void shouldForbidStandartFromBuyingMoreThanFiveBuns() {
            for (int i = 0; i < 5; i++) {
                service.createBun(10);
            }
            service.updateBuyer(1, null, 1000, null);

            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, null, 6));
            assertEquals(8, service.getAllBunsInfo().get("stockCount"));
        }

        @Test
        @DisplayName("Ошибка: количество булочек <= 0")
        void shouldFailWhenQuantityIsZeroOrNegative() {
            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, null, 0));
            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(1, null, -2));
        }

        @Test
        @DisplayName("Ошибка: на складе меньше булочек, чем запрошено")
        void shouldFailWhenNotEnoughStock() {
            assertThrows(IllegalArgumentException.class, () -> service.buyBuns(2, null, 4));
            assertEquals(3, service.getAllBunsInfo().get("stockCount"));
            assertEquals(500, service.getBuyerById(2).getWallet());
        }

        @Test
        @DisplayName("Ошибка: недостаточно средств на счете (состояние склада и баланса не меняется)")
        void shouldFailWhenInsufficientFundsAndKeepStateIntact() {
            service.updateBuyer(1, null, 50, null);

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
