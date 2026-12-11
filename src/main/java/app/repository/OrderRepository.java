package app.repository;

import app.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    @EntityGraph(attributePaths = {"buyer", "bun"})
    @Query("SELECT o FROM Order o ORDER BY o.id ASC")
    List<Order> findAllWithDetails();

    @EntityGraph(attributePaths = {"buyer", "bun"})
    @Query("SELECT o FROM Order o WHERE o.id = :id")
    Optional<Order> findByIdWithDetails(@Param("id") int id);

    @EntityGraph(attributePaths = {"buyer", "bun"})
    @Query("SELECT o FROM Order o WHERE o.buyer.id = :buyerId ORDER BY o.id ASC")
    List<Order> findAllByBuyerIdWithDetails(@Param("buyerId") int buyerId);

    boolean existsByBuyerId(int buyerId);

    boolean existsByBunId(int bunId);

    @Query("SELECT o.bun.id FROM Order o WHERE o.bun IS NOT NULL")
    List<Integer> findAllReservedBunIds();
}
