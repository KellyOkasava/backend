package app.repository;

import app.model.Bun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BunRepository extends JpaRepository<Bun, Integer> {
    List<Bun> findAllByOrderByIdAsc();
}