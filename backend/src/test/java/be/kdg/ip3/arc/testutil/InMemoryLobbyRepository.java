package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyRepository;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryLobbyRepository implements LobbyRepository {

    private final Map<String, Lobby> lobbies = new ConcurrentHashMap<>();

    @Override
    public Lobby save(Lobby lobby) {
        lobbies.put(lobby.getLobbyId().id(), lobby);
        return lobby;
    }

    @Override
    public Optional<Lobby> findById(LobbyId lobbyId) {
        return Optional.ofNullable(lobbies.get(lobbyId.id()));
    }

    @Override
    public List<Lobby> findByGameId(GameId gameId) {
        return lobbies.values().stream()
                .filter(l -> l.getGameId().equals(gameId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Lobby> findByGameIdAndStatus(GameId gameId, LobbyStatus status) {
        return lobbies.values().stream()
                .filter(l -> l.getGameId().equals(gameId) && l.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Lobby lobby) {
        lobbies.remove(lobby.getLobbyId().id());
    }

    @Override
    public boolean existsById(LobbyId lobbyId) {
        return lobbies.containsKey(lobbyId.id());
    }

    @Override
    public List<Lobby> findByStatus(LobbyStatus status) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Lobby> findByStatusOrderByEndedAtDesc(LobbyStatus status) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == status)
                .sorted((l1, l2) -> {
                    if (l1.getEndedAt() == null && l2.getEndedAt() == null) return 0;
                    if (l1.getEndedAt() == null) return 1;
                    if (l2.getEndedAt() == null) return -1;
                    return l2.getEndedAt().dateTime().compareTo(l1.getEndedAt().dateTime());
                })
                .collect(Collectors.toList());
    }

    @Override
    public int countPlayersInGameByGameId(GameId gameId) {
        return lobbies.values().stream()
                .filter(l -> l.getGameId().equals(gameId) && l.getStatus() == LobbyStatus.IN_PROGRESS)
                .mapToInt(l -> l.getParticipantIds().size())
                .sum();
    }

    @Override
    public long countWinsByProfileId(ProfileId profileId) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == LobbyStatus.COMPLETED)
                .filter(l -> profileId.equals(l.getWinnerId()))
                .count();
    }

    @Override
    public long countLossesByProfileId(ProfileId profileId) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == LobbyStatus.COMPLETED)
                .filter(l -> profileId.equals(l.getLoserId()))
                .count();
    }

    @Override
    public long countDrawsByProfileId(ProfileId profileId) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == LobbyStatus.COMPLETED)
                .filter(l -> l.getParticipantIds().contains(profileId))
                .filter(l -> l.getWinnerId() == null && l.getLoserId() == null)
                .count();
    }

    @Override
    public long countWinsByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == LobbyStatus.COMPLETED)
                .filter(l -> l.getGameId().equals(gameId))
                .filter(l -> profileId.equals(l.getWinnerId()))
                .count();
    }

    @Override
    public long countLossesByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == LobbyStatus.COMPLETED)
                .filter(l -> l.getGameId().equals(gameId))
                .filter(l -> profileId.equals(l.getLoserId()))
                .count();
    }

    @Override
    public long countDrawsByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == LobbyStatus.COMPLETED)
                .filter(l -> l.getGameId().equals(gameId))
                .filter(l -> l.getParticipantIds().contains(profileId))
                .filter(l -> l.getWinnerId() == null && l.getLoserId() == null)
                .count();
    }

    @Override
    public List<GameId> findDistinctGameIdsByProfileId(ProfileId profileId) {
        return lobbies.values().stream()
                .filter(l -> l.getParticipantIds().contains(profileId))
                .map(Lobby::getGameId)
                .distinct()
                .collect(Collectors.toList());
    }

    public long countCompletedGamesByProfileId(ProfileId profileId) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == LobbyStatus.COMPLETED)
                .filter(l -> l.getParticipantIds().contains(profileId))
                .count();
    }

    public long countCompletedGamesByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == LobbyStatus.COMPLETED)
                .filter(l -> l.getGameId().equals(gameId))
                .filter(l -> l.getParticipantIds().contains(profileId))
                .count();
    }

    public void clear() {
        lobbies.clear();
    }

    public int count() {
        return lobbies.size();
    }

    public List<Lobby> findAll() {
        return new ArrayList<>(lobbies.values());
    }
}
