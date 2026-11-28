package app.repository;

import app.model.Buyer;

import java.util.List;
import java.util.Optional;

public interface BuyerRepository {
    Buyer save(String status, int wallet);
    Optional<Buyer> findById(int id);
    List<Buyer> findAll();
    boolean deleteById(int id);
}
