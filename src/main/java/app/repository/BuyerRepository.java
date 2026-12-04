package app.repository;

import app.model.Buyer;
import app.model.BuyerStatus;

import java.util.List;
import java.util.Optional;

public interface BuyerRepository {
    Buyer save(BuyerStatus status, int wallet);
    Optional<Buyer> findById(int id);
    List<Buyer> findAll();
    boolean deleteById(int id);
}
