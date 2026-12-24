package app.service;

import app.dto.*;
import app.model.Bun;
import app.model.Buyer;
import app.model.BuyerStatus;
import app.model.Order;
import app.repository.BunRepository;
import app.repository.BuyerRepository;
import app.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BakeryService {

    private final BunRepository bunRepository;
    private final BuyerRepository buyerRepository;
    private final OrderRepository orderRepository;
    private final String adminToken;

    public BakeryService(
            BunRepository bunRepository,
            BuyerRepository buyerRepository,
            OrderRepository orderRepository,
            @Value("${bakery.admin.token:secret-admin-token}") String adminToken) {
        this.bunRepository = bunRepository;
        this.buyerRepository = buyerRepository;
        this.orderRepository = orderRepository;
        this.adminToken = adminToken;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getAllBunsInfo() {
        List<Bun> buns = bunRepository.findAllByOrderByIdAsc();
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("stockCount", buns.size());
        info.put("buns", buns);
        return info;
    }

    @Transactional(readOnly = true)
    public Bun getBunById(int id) {
        return bunRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Булочка с ID " + id + " не найдена"));
    }

    @Transactional
    public Bun createBun(int price) {
        return createBun(price, null);
    }

    @Transactional
    public Bun createBun(int price, String name) {
        if (price <= 0) {
            throw new IllegalArgumentException("Цена булочки должна быть больше 0");
        }
        Bun bun = new Bun(null, price, name);
        return bunRepository.save(bun);
    }

    @Transactional
    public Bun updateBunPrice(int id, int newPrice) {
        return updateBun(id, newPrice, null);
    }

    @Transactional
    public Bun updateBun(int id, int newPrice, String newName) {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("Новая цена должна быть больше 0");
        }
        Bun bun = getBunById(id);
        bun.setPrice(newPrice);
        if (newName != null && !newName.isBlank()) {
            bun.setName(newName);
        }
        return bunRepository.save(bun);
    }

    @Transactional
    public void deleteBun(int id) {
        Bun bun = getBunById(id);
        if (orderRepository.existsByBunId(id)) {
            throw new IllegalArgumentException("Нельзя удалить булочку с ID " + id + ", так как на неё ссылаются существующие заказы");
        }
        bunRepository.delete(bun);
    }

    public void checkAdminAccess(String token) {
        if (token == null || token.isBlank() || !adminToken.equals(token)) {
            throw new SecurityException("Доступ запрещен: неверный или отсутствует токен администратора");
        }
    }

    @Transactional(readOnly = true)
    public List<Buyer> getAllBuyers() {
        return buyerRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public List<Buyer> getBuyersByStatus(BuyerStatus status) {
        if (status == null) {
            return getAllBuyers();
        }
        return buyerRepository.findAllByOrderByIdAsc().stream()
                .filter(b -> b.getStatus() == status)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BuyerWithOrdersResponse> getAllBuyersWithOrders() {
        return buyerRepository.findAllWithOrders().stream()
                .map(this::toBuyerWithOrdersResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Buyer getBuyerById(int id) {
        return buyerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Покупатель с ID " + id + " не найден"));
    }

    private Buyer getBuyerByIdForUpdate(int id) {
        return buyerRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NoSuchElementException("Покупатель с ID " + id + " не найден"));
    }

    @Transactional(readOnly = true)
    public BuyerWithOrdersResponse getBuyerWithOrdersById(int id) {
        Buyer buyer = getBuyerById(id);
        List<OrderResponse> orders = orderRepository.findAllByBuyerIdWithDetails(id).stream()
                .map(this::toOrderResponse)
                .toList();
        return new BuyerWithOrdersResponse(
                buyer.getId(),
                buyer.getStatus(),
                buyer.getWallet(),
                orders.size(),
                orders
        );
    }

    @Transactional
    public Buyer createBuyer(BuyerStatus status, int wallet, String adminToken) {
        if (wallet < 0) {
            throw new IllegalArgumentException("Баланс кошелька не может быть отрицательным");
        }
        BuyerStatus validStatus = (status == null) ? BuyerStatus.STANDART : status;

        if (validStatus != BuyerStatus.STANDART) {
            checkAdminAccess(adminToken);
        }

        Buyer buyer = new Buyer(null, validStatus, wallet);
        return buyerRepository.save(buyer);
    }

    @Transactional
    public Buyer updateBuyer(int id, BuyerStatus newStatus, Integer newWallet, String adminToken) {
        Buyer buyer = getBuyerByIdForUpdate(id);
        if (newStatus != null) {
            if (newStatus != buyer.getStatus()) {
                checkAdminAccess(adminToken);
            }
            buyer.setStatus(newStatus);
        }
        if (newWallet != null) {
            checkAdminAccess(adminToken);
            if (newWallet < 0) {
                throw new IllegalArgumentException("Баланс не может быть отрицательным");
            }
            buyer.setWallet(newWallet);
        }
        return buyerRepository.save(buyer);
    }

    @Transactional
    public void deleteBuyer(int id, String adminToken) {
        checkAdminAccess(adminToken);
        Buyer buyer = getBuyerById(id);
        if (buyer.getStatus() == BuyerStatus.ADMIN) {
            throw new IllegalArgumentException("Нельзя удалить администратора");
        }
        if (orderRepository.existsByBuyerId(id)) {
            throw new IllegalArgumentException("Нельзя удалить покупателя с ID " + id + ", так как у него есть история заказов");
        }
        buyerRepository.delete(buyer);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllWithDetails().stream()
                .map(this::toOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(int id) {
        Order order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new NoSuchElementException("Заказ с ID " + id + " не найден"));
        return toOrderResponse(order);
    }

    @Transactional
    public OrderResponse createOrder(int buyerId, int bunId, String comment) {
        Buyer buyer = getBuyerByIdForUpdate(buyerId);
        if (buyer.getStatus() == BuyerStatus.ADMIN) {
            throw new IllegalArgumentException("Администратор не может оформлять заказы!");
        }
        Bun bun = getBunById(bunId);
        if (orderRepository.existsByBunId(bunId)) {
            throw new IllegalArgumentException("Булочка с ID " + bunId + " уже зарезервирована в другом заказе");
        }

        int priceToPay = calculateDiscountedPrice(bun.getPrice(), buyer.getStatus());
        if (buyer.getWallet() < priceToPay) {
            throw new IllegalArgumentException("Недостаточно средств для оформления заказа! Нужно: " + priceToPay + ", на счете: " + buyer.getWallet());
        }

        buyer.setWallet(buyer.getWallet() - priceToPay);
        buyerRepository.save(buyer);

        Order order = new Order(
                null,
                buyer,
                bun,
                bun.getPrice(),
                priceToPay,
                (comment == null || comment.isBlank()) ? "Предзаказ на булочку: " + bun.getName() : comment
        );
        Order saved = orderRepository.save(order);
        return toOrderResponse(saved);
    }

    @Transactional
    public OrderResponse updateOrder(int id, Integer newBuyerId, Integer newBunId, String newComment) {
        Order order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new NoSuchElementException("Заказ с ID " + id + " не найден"));

        int oldBuyerId = order.getBuyer().getId();
        boolean buyerChanged = newBuyerId != null && !Objects.equals(newBuyerId, oldBuyerId);

        Bun oldBun = order.getBun();
        boolean bunChanged = newBunId != null && (oldBun == null || !Objects.equals(newBunId, oldBun.getId()));

        if (buyerChanged || bunChanged) {
            Buyer oldBuyer;
            Buyer targetBuyer;
            if (buyerChanged) {
                if (oldBuyerId < newBuyerId) {
                    oldBuyer = getBuyerByIdForUpdate(oldBuyerId);
                    targetBuyer = getBuyerByIdForUpdate(newBuyerId);
                } else {
                    targetBuyer = getBuyerByIdForUpdate(newBuyerId);
                    oldBuyer = getBuyerByIdForUpdate(oldBuyerId);
                }
                if (targetBuyer.getStatus() == BuyerStatus.ADMIN) {
                    throw new IllegalArgumentException("Администратор не может быть владельцем заказа!");
                }
            } else {
                oldBuyer = getBuyerByIdForUpdate(oldBuyerId);
                targetBuyer = oldBuyer;
            }

            Bun targetBun = oldBun;
            if (bunChanged) {
                targetBun = getBunById(newBunId);
                if (orderRepository.existsByBunId(newBunId)) {
                    throw new IllegalArgumentException("Булочка с ID " + newBunId + " уже зарезервирована в другом заказе");
                }
            }

            int newPriceSnapshot = bunChanged ? targetBun.getPrice() : order.getBunPriceSnapshot();
            int newTotalPaid = calculateDiscountedPrice(newPriceSnapshot, targetBuyer.getStatus());
            int oldTotalPaid = order.getTotalPaid();

            if (!buyerChanged) {
                int diff = newTotalPaid - oldTotalPaid;
                if (diff > 0 && oldBuyer.getWallet() < diff) {
                    throw new IllegalArgumentException("Недостаточно средств для изменения заказа! Нужно доплатить: " + diff + ", на счете: " + oldBuyer.getWallet());
                }
                oldBuyer.setWallet(oldBuyer.getWallet() - diff);
                buyerRepository.save(oldBuyer);
            } else {
                if (targetBuyer.getWallet() < newTotalPaid) {
                    throw new IllegalArgumentException("Недостаточно средств у нового покупателя! Нужно: " + newTotalPaid + ", на счете: " + targetBuyer.getWallet());
                }
                oldBuyer.setWallet(oldBuyer.getWallet() + oldTotalPaid);
                targetBuyer.setWallet(targetBuyer.getWallet() - newTotalPaid);
                buyerRepository.save(oldBuyer);
                buyerRepository.save(targetBuyer);
            }

            order.setBuyer(targetBuyer);
            order.setBun(targetBun);
            order.setBunPriceSnapshot(newPriceSnapshot);
            order.setTotalPaid(newTotalPaid);
        }

        if (newComment != null && !newComment.isBlank()) {
            order.setComment(newComment);
        }

        Order saved = orderRepository.save(order);
        return toOrderResponse(saved);
    }

    @Transactional
    public void deleteOrder(int id, String adminToken) {
        checkAdminAccess(adminToken);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Заказ с ID " + id + " не найден"));
        orderRepository.delete(order);
    }

    @Transactional
    public PurchaseResponse buyBuns(int buyerId, Integer bunId, Integer quantity) {
        if (quantity != null && quantity <= 0) {
            throw new IllegalArgumentException("Количество булочек должно быть больше 0");
        }

        Buyer buyer = getBuyerByIdForUpdate(buyerId);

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
            List<Integer> reservedList = orderRepository.findAllReservedBunIds();
            Set<Integer> reservedBunIds = reservedList == null ? Set.of() : new HashSet<>(reservedList);
            List<Bun> availableBuns = bunRepository.findAllByOrderByIdAsc().stream()
                    .filter(b -> !reservedBunIds.contains(b.getId()))
                    .toList();
            if (availableBuns.size() < count) {
                throw new IllegalArgumentException("На складе недостаточно свободных булочек! Доступно: " + availableBuns.size());
            }
            for (int i = 0; i < count; i++) {
                bunsToBuy.add(availableBuns.get(i));
            }
        }

        long rawTotalPrice = 0;
        for (Bun b : bunsToBuy) {
            rawTotalPrice += b.getPrice();
        }

        long discountedTotal = (buyer.getStatus() == BuyerStatus.VIP)
                ? (long) Math.ceil(rawTotalPrice * 0.8)
                : rawTotalPrice;

        if (discountedTotal > Integer.MAX_VALUE || buyer.getWallet() < discountedTotal) {
            throw new IllegalArgumentException("Недостаточно средств! Нужно: " + discountedTotal + ", на счете: " + buyer.getWallet());
        }

        int finalPrice = (int) discountedTotal;
        buyer.setWallet(buyer.getWallet() - finalPrice);
        buyerRepository.save(buyer);

        List<Integer> createdOrderIds = new ArrayList<>();
        int remainingToDistribute = finalPrice;

        for (int i = 0; i < bunsToBuy.size(); i++) {
            Bun b = bunsToBuy.get(i);
            if (orderRepository.existsByBunId(b.getId())) {
                throw new IllegalArgumentException("Булочка с ID " + b.getId() + " уже зарезервирована в активном заказе");
            }
            int itemPaid;
            if (i == bunsToBuy.size() - 1) {
                itemPaid = remainingToDistribute;
            } else {
                itemPaid = (int) (((long) b.getPrice() * finalPrice) / rawTotalPrice);
                remainingToDistribute -= itemPaid;
            }

            Order order = new Order(
                    null,
                    buyer,
                    null,
                    b.getPrice(),
                    itemPaid,
                    "Прямая покупка: " + b.getName()
            );
            Order savedOrder = orderRepository.save(order);
            createdOrderIds.add(savedOrder.getId());
            bunRepository.delete(b);
        }

        int remainingStock = (int) bunRepository.count();

        return new PurchaseResponse(
                "Покупка успешно совершена!",
                buyer.getId(),
                buyer.getStatus(),
                bunsToBuy.size(),
                finalPrice,
                buyer.getWallet(),
                remainingStock,
                createdOrderIds
        );
    }

    private int calculateDiscountedPrice(int basePrice, BuyerStatus status) {
        if (status == BuyerStatus.VIP) {
            long discounted = (long) Math.ceil(basePrice * 0.8);
            return (int) Math.min(Integer.MAX_VALUE, discounted);
        }
        return basePrice;
    }

    private OrderResponse toOrderResponse(Order order) {
        Buyer buyer = order.getBuyer();
        Bun bun = order.getBun();
        return new OrderResponse(
                order.getId(),
                buyer.getId(),
                buyer.getStatus(),
                bun != null ? bun.getId() : null,
                bun != null ? bun.getName() : "Товар выкуплен со склада",
                order.getBunPriceSnapshot(),
                order.getTotalPaid(),
                order.getComment(),
                order.getCreatedAt()
        );
    }

    private BuyerWithOrdersResponse toBuyerWithOrdersResponse(Buyer buyer) {
        List<OrderResponse> orderResponses = buyer.getOrders().stream()
                .map(this::toOrderResponse)
                .toList();
        return new BuyerWithOrdersResponse(
                buyer.getId(),
                buyer.getStatus(),
                buyer.getWallet(),
                orderResponses.size(),
                orderResponses
        );
    }
}