package be.kdg.ip3.arc.gamecatalog.infrastructure.jpa;

import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaGameRepository extends JpaRepository<JpaGameEntity, String> {
    Optional<JpaGameEntity> findByName(String name);
    List<JpaGameEntity> findByStatus(GameStatus status);
    boolean existsByName(String name);
}
