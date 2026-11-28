package app.service;

import app.dto.PurchaseResponse;
import app.model.Bun;
import app.model.Buyer;
import app.repository.BunRepository;
import app.repository.BuyerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BakeryService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("standart", "vip", "admin");

    private final BunRepository bunRepository;
    private final BuyerRepository buyerRepository;

    public BakeryService(BunRepository bunRepository, BuyerRepository buyerRepository) {
        this.bunRepository = bunRepository;
        this.buyerRepository = buyerRepository;
    }

    @PostConstruct
    public void initDefaultData() {
        createBun(67);
        createBun(67);
        createBun(75);
        buyerRepository.save("standart", 200);
        buyerRepository.save("VIP", 500);
        buyerRepository.save("admin", 0);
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

    public void checkAdminAccess(Integer adminId) {
        if (adminId == null) {
            throw new IllegalArgumentException("Доступ запрещен: необходимо указать adminId");
        }
        Buyer user = getBuyerById(adminId);
        if (!"admin".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("Доступ запрещен: пользователь с ID " + adminId + " не является admin");
        }
    }

    public List<Buyer> getAllBuyers() {
        return buyerRepository.findAll();
    }

    public Buyer getBuyerById(int id) {
        return buyerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Покупатель с ID " + id + " не найден"));
    }

    public Buyer createBuyer(String status, int wallet, Integer adminId) {
        if (wallet < 0) {
            throw new IllegalArgumentException("Баланс кошелька не может быть отрицательным");
        }
        String validStatus = (status == null || status.isBlank()) ? "standart" : normalizeStatus(status);

        if (!"standart".equalsIgnoreCase(validStatus)) {
            checkAdminAccess(adminId);
        }

        return buyerRepository.save(validStatus, wallet);
    }

    public Buyer updateBuyer(int id, String newStatus, Integer newWallet, Integer adminId) {
        Buyer buyer = getBuyerById(id);
        if (newStatus != null && !newStatus.isBlank()) {
            String validStatus = normalizeStatus(newStatus);
            if (!validStatus.equalsIgnoreCase(buyer.getStatus())) {
                checkAdminAccess(adminId);
            }
            buyer.setStatus(validStatus);
        }
        if (newWallet != null) {
            if (newWallet < 0) {
                throw new IllegalArgumentException("Баланс не может быть отрицательным");
            }
            buyer.setWallet(newWallet);
        }
        return buyer;
    }

    public void deleteBuyer(int id) {
        if (!buyerRepository.deleteById(id)) {
            throw new NoSuchElementException("Покупатель с ID " + id + " не найден");
        }
    }

    public PurchaseResponse buyBuns(int buyerId, Integer bunId, Integer quantity) {
        Buyer buyer = getBuyerById(buyerId);

        if ("admin".equalsIgnoreCase(buyer.getStatus())) {
            throw new IllegalArgumentException("Администратор не может покупать булочки!");
        }

        List<Bun> bunsToBuy = new ArrayList<>();

        if (bunId != null) {
            bunsToBuy.add(getBunById(bunId));
        } else {
            int count = (quantity == null) ? 1 : quantity;
            if (count <= 0) {
                throw new IllegalArgumentException("Количество булочек должно быть больше 0");
            }
            if ("standart".equalsIgnoreCase(buyer.getStatus()) && count > 5) {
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

        int totalPrice = 0;
        for (Bun b : bunsToBuy) {
            totalPrice += b.getPrice();
        }

        if ("VIP".equalsIgnoreCase(buyer.getStatus())) {
            totalPrice = (int) Math.ceil(totalPrice * 0.8);
        }

        if (buyer.getWallet() < totalPrice) {
            throw new IllegalArgumentException("Недостаточно средств! Нужно: " + totalPrice + ", на счете: " + buyer.getWallet());
        }

        buyer.setWallet(buyer.getWallet() - totalPrice);
        for (Bun b : bunsToBuy) {
            bunRepository.deleteById(b.getId());
        }

        return new PurchaseResponse(
                "Покупка успешно совершена!",
                buyer.getId(),
                buyer.getStatus(),
                bunsToBuy.size(),
                totalPrice,
                buyer.getWallet(),
                bunRepository.count()
        );
    }

    private String normalizeStatus(String status) {
        String trimmed = status.trim();
        if (!ALLOWED_STATUSES.contains(trimmed.toLowerCase())) {
            throw new IllegalArgumentException("Недопустимый статус: " + status + ". Разрешены: standart, VIP, admin");
        }
        if ("vip".equalsIgnoreCase(trimmed)) {
            return "VIP";
        }
        return trimmed.toLowerCase();
    }
}
