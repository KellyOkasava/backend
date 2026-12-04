package app.repository;

import app.model.Bun;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryBunRepository implements BunRepository {

    private final Map<Integer, Bun> storage = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Bun save(int price) {
        Bun bun = new Bun(nextId++, price);
        storage.put(bun.getId(), bun);
        return bun;
    }

    @Override
    public Optional<Bun> findById(int id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Bun> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteById(int id) {
        return storage.remove(id) != null;
    }

    @Override
    public int count() {
        return storage.size();
    }
}
