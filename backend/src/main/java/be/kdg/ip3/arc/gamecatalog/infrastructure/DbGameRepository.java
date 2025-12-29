package be.kdg.ip3.arc.gamecatalog.infrastructure;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import be.kdg.ip3.arc.gamecatalog.infrastructure.jpa.JpaGameEntity;
import be.kdg.ip3.arc.gamecatalog.infrastructure.jpa.JpaGameRepository;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbGameRepository implements GameRepository {
    private final JpaGameRepository jpaGameRepository;

    public DbGameRepository(JpaGameRepository jpaGameRepository) {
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
        return jpaGameRepository.findById(gameId.id())
                .map(JpaGameEntity::toDomain);
    }

    @Override
    public Optional<Game> findByNameIgnoreCase(String name) {
        return jpaGameRepository.findByNameIgnoreCase(name)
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
    public List<Game> findAllWithFilters(String search, String sortBy, String sortOrder) {
        List<JpaGameEntity> entities = jpaGameRepository.findAllWithSearch(search);
        return sortAndMapToDomain(entities, sortBy, sortOrder);
    }

    @Override
    public List<Game> findAllActiveWithFilters(String search, String sortBy, String sortOrder) {
        List<JpaGameEntity> entities = jpaGameRepository.findAllActiveWithSearch(search);
        return sortAndMapToDomain(entities, sortBy, sortOrder);
    }

    private List<Game> sortAndMapToDomain(List<JpaGameEntity> entities, String sortBy, String sortOrder) {
        boolean ascending = sortOrder == null || !sortOrder.equalsIgnoreCase("desc");

        Comparator<JpaGameEntity> comparator = switch (sortBy != null ? sortBy.toLowerCase() : "name") {
            case "date", "registeredat" -> Comparator.comparing(JpaGameEntity::getRegisteredAt);
            case "status" -> Comparator.comparing(e -> e.getStatus().name());
            case "online" -> Comparator.comparing(e -> JpaGameEntity.toDomain(e).isOnline());
            default -> Comparator.comparing(JpaGameEntity::getName, String.CASE_INSENSITIVE_ORDER);
        };

        if (!ascending) {
            comparator = comparator.reversed();
        }

        return entities.stream()
                .sorted(comparator)
                .map(JpaGameEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(GameId gameId) {
        jpaGameRepository.deleteById(gameId.id());
    }

    @Override
    public List<Game> findAllByIds(List<GameId> gameIds) {
        if (gameIds == null || gameIds.isEmpty()) {
            return List.of();
        }
        List<String> ids = gameIds.stream()
                .map(GameId::id)
                .collect(Collectors.toList());
        return jpaGameRepository.findAllById(ids).stream()
                .map(JpaGameEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByName(String name) {
        return jpaGameRepository.existsByName(name);
    }

    @Override
    public Optional<Integer> findCreditRewardByGameIdAndAchievementCode(GameId gameId, String achievementCode) {
        return jpaGameRepository.findCreditRewardByGameIdAndAchievementCode(gameId.id(), achievementCode);
    }
}