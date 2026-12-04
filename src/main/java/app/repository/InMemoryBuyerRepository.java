package app.repository;

import app.model.Buyer;
import app.model.BuyerStatus;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryBuyerRepository implements BuyerRepository {

    private final Map<Integer, Buyer> storage = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Buyer save(BuyerStatus status, int wallet) {
        Buyer buyer = new Buyer(nextId++, status, wallet);
        storage.put(buyer.getId(), buyer);
        return buyer;
    }

    @Override
    public Optional<Buyer> findById(int id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Buyer> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteById(int id) {
        return storage.remove(id) != null;
    }
}
