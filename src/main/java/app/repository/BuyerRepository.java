package app.repository;

import app.model.Buyer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BuyerRepository extends JpaRepository<Buyer, Integer> {

    List<Buyer> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"orders", "orders.bun"})
    @Query("SELECT DISTINCT b FROM Buyer b ORDER BY b.id ASC")
    List<Buyer> findAllWithOrders();
}