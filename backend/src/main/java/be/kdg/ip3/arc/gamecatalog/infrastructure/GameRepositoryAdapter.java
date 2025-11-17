package be.kdg.ip3.arc.gamecatalog.infrastructure;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameId;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import be.kdg.ip3.arc.gamecatalog.infrastructure.jpa.JpaGameEntity;
import be.kdg.ip3.arc.gamecatalog.infrastructure.jpa.JpaGameRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class GameRepositoryAdapter implements GameRepository {
    private final JpaGameRepository jpaGameRepository;

    public GameRepositoryAdapter(JpaGameRepository jpaGameRepository) {
        this.jpaGameRepository = jpaGameRepository;
    }

    @Override
    public Game save(Game game) {
        JpaGameEntity entity = JpaGameEntity.toEntity(game);
        JpaGameEntity saved = jpaGameRepository.save(entity);
        return JpaGameEntity.toDomain(saved);
    }

    @Override
    public Optional<Game> findById(GameId gameId) {
        return jpaGameRepository.findById(gameId.value())
                .map(JpaGameEntity::toDomain);
    }

    @Override
    public Optional<Game> findByName(String name) {
        return jpaGameRepository.findByName(name)
                .map(JpaGameEntity::toDomain);
    }

    @Override
    public List<Game> findAll() {
        return jpaGameRepository.findAll().stream()
                .map(JpaGameEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Game> findAllActive() {
        return jpaGameRepository.findByStatus(GameStatus.ACTIVE).stream()
                .map(JpaGameEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(GameId gameId) {
        jpaGameRepository.deleteById(gameId.value());
    }

    @Override
    public boolean existsByName(String name) {
        return jpaGameRepository.existsByName(name);
    }


}






