package app.repository;

import app.model.Bun;

import java.util.List;
import java.util.Optional;

public interface BunRepository {
    Bun save(int price);
    Optional<Bun> findById(int id);
    List<Bun> findAll();
    boolean deleteById(int id);
    int count();
}
