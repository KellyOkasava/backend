package app.service;

import app.dto.PurchaseResponse;
import app.model.Bun;
import app.model.Buyer;
import app.model.BuyerStatus;
import app.repository.BunRepository;
import app.repository.BuyerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BakeryService {

    private final BunRepository bunRepository;
    private final BuyerRepository buyerRepository;
    private final String adminToken;

    public BakeryService(
            BunRepository bunRepository,
            BuyerRepository buyerRepository,
            @Value("${bakery.admin.token:secret-admin-token}") String adminToken) {
        this.bunRepository = bunRepository;
        this.buyerRepository = buyerRepository;
        this.adminToken = adminToken;
    }

    @PostConstruct
    public void initDefaultData() {
        createBun(67);
        createBun(67);
        createBun(75);
        buyerRepository.save(BuyerStatus.STANDART, 200);
        buyerRepository.save(BuyerStatus.VIP, 500);
        buyerRepository.save(BuyerStatus.ADMIN, 0);
    }


    public Map<String, Object> getAllBunsInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("stockCount", bunRepository.count());
        info.put("buns", bunRepository.findAll());
        return info;
    }

    public Bun getBunById(int id) {
        return bunRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Булочка с ID " + id + " не найдена"));
    }

    public Bun createBun(int price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Цена булочки должна быть больше 0");
        }
        return bunRepository.save(price);
    }

    public Bun updateBunPrice(int id, int newPrice) {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("Новая цена должна быть больше 0");
        }
        Bun bun = getBunById(id);
        bun.setPrice(newPrice);
        return bun;
    }

    public void deleteBun(int id) {
        if (!bunRepository.deleteById(id)) {
            throw new NoSuchElementException("Булочка с ID " + id + " не найдена");
        }
    }

        public void checkAdminAccess(String token) {
        if (token == null || token.isBlank() || !adminToken.equals(token)) {
            throw new SecurityException("Доступ запрещен: неверный или отсутствует токен администратора");
        }
    }

    public List<Buyer> getAllBuyers() {
        return buyerRepository.findAll();
    }

    public Buyer getBuyerById(int id) {
        return buyerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Покупатель с ID " + id + " не найден"));
    }

    public Buyer createBuyer(BuyerStatus status, int wallet, String adminToken) {
        if (wallet < 0) {
            throw new IllegalArgumentException("Баланс кошелька не может быть отрицательным");
        }
        BuyerStatus validStatus = (status == null) ? BuyerStatus.STANDART : status;

        if (validStatus != BuyerStatus.STANDART) {
            checkAdminAccess(adminToken);
        }

        return buyerRepository.save(validStatus, wallet);
    }

    public Buyer updateBuyer(int id, BuyerStatus newStatus, Integer newWallet, String adminToken) {
        Buyer buyer = getBuyerById(id);
        if (newStatus != null) {
            if (newStatus != buyer.getStatus()) {
                checkAdminAccess(adminToken);
            }
            buyer.setStatus(newStatus);
        }
        if (newWallet != null) {
            if (newWallet < 0) {
                throw new IllegalArgumentException("Баланс не может быть отрицательным");
            }
            buyer.setWallet(newWallet);
        }
        return buyer;
    }

    public void deleteBuyer(int id, String adminToken) {
        checkAdminAccess(adminToken);
        Buyer buyer = getBuyerById(id);
        if (buyer.getStatus() == BuyerStatus.ADMIN) {
            throw new IllegalArgumentException("Нельзя удалить администратора");
        }
        buyerRepository.deleteById(id);
    }

       public PurchaseResponse buyBuns(int buyerId, Integer bunId, Integer quantity) {
        if (quantity != null && quantity <= 0) {
            throw new IllegalArgumentException("Количество булочек должно быть больше 0");
        }

        Buyer buyer = getBuyerById(buyerId);

        if (buyer.getStatus() == BuyerStatus.ADMIN) {
            throw new IllegalArgumentException("Администратор не может покупать булочки!");
        }

        List<Bun> bunsToBuy = new ArrayList<>();

        if (bunId != null) {
            if (quantity != null && quantity > 1) {
                throw new IllegalArgumentException("При указании bunId можно купить только 1 конкретную булочку");
            }
            bunsToBuy.add(getBunById(bunId));
        } else {
            int count = (quantity == null) ? 1 : quantity;
            if (buyer.getStatus() == BuyerStatus.STANDART && count > 5) {
                throw new IllegalArgumentException("Обычный клиент (standart) не может купить больше 5 булочек за раз");
            }
            int currentStock = bunRepository.count();
            if (currentStock < count) {
                throw new IllegalArgumentException("На складе недостаточно булочек! Осталось: " + currentStock);
            }
            List<Bun> availableBuns = bunRepository.findAll();
            for (int i = 0; i < count; i++) {
                bunsToBuy.add(availableBuns.get(i));
            }
        }

        long totalPrice = 0;
        for (Bun b : bunsToBuy) {
            totalPrice += b.getPrice();
        }

        if (buyer.getStatus() == BuyerStatus.VIP) {
            totalPrice = (long) Math.ceil(totalPrice * 0.8);
        }

        if (buyer.getWallet() < totalPrice) {
            throw new IllegalArgumentException("Недостаточно средств! Нужно: " + totalPrice + ", на счете: " + buyer.getWallet());
        }

        int finalPrice = (int) totalPrice;
        buyer.setWallet(buyer.getWallet() - finalPrice);
        for (Bun b : bunsToBuy) {
            bunRepository.deleteById(b.getId());
        }

        return new PurchaseResponse(
                "Покупка успешно совершена!",
                buyer.getId(),
                buyer.getStatus(),
                bunsToBuy.size(),
                finalPrice,
                buyer.getWallet(),
                bunRepository.count()
        );
    }
}
