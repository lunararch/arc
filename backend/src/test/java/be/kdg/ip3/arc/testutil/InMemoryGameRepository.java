package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryGameRepository implements GameRepository {

    private final Map<String, Game> games = new ConcurrentHashMap<>();

    @Override
    public Game save(Game game) {
        games.put(game.getGameId().id(), game);
        return game;
    }

    @Override
    public Optional<Game> findById(GameId gameId) {
        return Optional.ofNullable(games.get(gameId.id()));
    }

    @Override
    public Optional<Game> findByName(String name) {
        return games.values().stream()
                .filter(g -> g.getName().equals(name))
                .findFirst();
    }

    @Override
    public Optional<Game> findByNameIgnoreCase(String name) {
        return games.values().stream()
                .filter(g -> g.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public List<Game> findAll() {
        return new ArrayList<>(games.values());
    }

    @Override
    public List<Game> findAllActive() {
        return games.values().stream()
                .filter(Game::isOnline)
                .collect(Collectors.toList());
    }

    @Override
    public List<Game> findAllWithFilters(String search, String sortBy, String sortOrder) {
        List<Game> result = new ArrayList<>(games.values());
        
        if (search != null && !search.isBlank()) {
            String searchLower = search.toLowerCase();
            result = result.stream()
                    .filter(g -> g.getName().toLowerCase().contains(searchLower) 
                            || (g.getDescription() != null && g.getDescription().toLowerCase().contains(searchLower)))
                    .collect(Collectors.toList());
        }
        
        if (sortBy != null) {
            Comparator<Game> comparator = switch (sortBy.toLowerCase()) {
                case "name" -> Comparator.comparing(Game::getName);
                case "registeredat" -> Comparator.comparing(g -> g.getRegisteredAt().dateTime());
                default -> Comparator.comparing(Game::getName);
            };
            
            if ("desc".equalsIgnoreCase(sortOrder)) {
                comparator = comparator.reversed();
            }
            
            result.sort(comparator);
        }
        
        return result;
    }

    @Override
    public List<Game> findAllActiveWithFilters(String search, String sortBy, String sortOrder) {
        return findAllWithFilters(search, sortBy, sortOrder).stream()
                .filter(Game::isOnline)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(GameId gameId) {
        games.remove(gameId.id());
    }

    @Override
    public boolean existsByName(String name) {
        return games.values().stream()
                .anyMatch(g -> g.getName().equals(name));
    }

    @Override
    public Optional<Integer> findCreditRewardByGameIdAndAchievementCode(GameId gameId, String achievementCode) {
        return findById(gameId)
                .flatMap(game -> game.getAchievementDefinitions().stream()
                        .filter(ad -> ad.getCode().equals(achievementCode))
                        .map(ad -> ad.getCreditReward())
                        .findFirst());
    }

    public void clear() {
        games.clear();
    }

    public int count() {
        return games.size();
    }
}
