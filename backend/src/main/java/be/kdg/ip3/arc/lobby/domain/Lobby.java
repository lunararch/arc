package be.kdg.ip3.arc.lobby.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
@AggregateRoot
public class Lobby {
    private static final Logger log = LoggerFactory.getLogger(Lobby.class);
    private static final int AUTO_START_TIMEOUT_SECONDS = 60;
    private static final int SINGLE_PLAYER_WAIT_SECONDS = 60;
    
    private final LobbyId lobbyId;
    private final String gameId;
    private String externalGameId;
    private String hostUserId;
    private final String name;
    private LobbyStatus status;
    private final int minPlayers;
    private final int maxPlayers;
    private final List<String> participantIds;
    private final List<String> readyParticipantIds;
    private final LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime readyStartTime;
    private String winnerId;
    private String loserId;

    public Lobby(String gameId, String hostUserId, String name, int minPlayers, int maxPlayers) {
        if (gameId == null || gameId.isBlank()) {
            throw new IllegalArgumentException("Game ID cannot be null or empty");
        }
        if (hostUserId == null || hostUserId.isBlank()) {
            throw new IllegalArgumentException("Host user ID cannot be null or empty");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Lobby name cannot be null or empty");
        }
        if (minPlayers < 1) {
            throw new IllegalArgumentException("Min players must be at least 1");
        }
        if (maxPlayers < minPlayers) {
            throw new IllegalArgumentException("Max players must be >= min players");
        }

        this.lobbyId = LobbyId.generate();
        this.gameId = gameId;
        this.externalGameId = null;
        this.hostUserId = hostUserId;
        this.name = name;
        this.status = LobbyStatus.WAITING;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.participantIds = new ArrayList<>();
        this.participantIds.add(hostUserId);
        this.readyParticipantIds = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.readyStartTime = null;
        this.winnerId = null;
        this.loserId = null;
    }

    private Lobby(LobbyId lobbyId, String gameId, String externalGameId, String hostUserId, String name,
                  LobbyStatus status, int minPlayers, int maxPlayers,
                  List<String> participantIds, List<String> readyParticipantIds,
                  LocalDateTime createdAt, LocalDateTime startedAt, LocalDateTime endedAt,
                  LocalDateTime readyStartTime, String winnerId, String loserId) {
        this.lobbyId = lobbyId;
        this.gameId = gameId;
        this.externalGameId = externalGameId;
        this.hostUserId = hostUserId;
        this.name = name;
        this.status = status;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.participantIds = new ArrayList<>(participantIds);
        this.readyParticipantIds = new ArrayList<>(readyParticipantIds != null ? readyParticipantIds : new ArrayList<>());
        this.createdAt = createdAt;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.readyStartTime = readyStartTime;
        this.winnerId = winnerId;
        this.loserId = loserId;
    }

    public static Lobby reconstruct(LobbyId lobbyId, String gameId, String externalGameId, String hostUserId, String name,
                                     LobbyStatus status, int minPlayers, int maxPlayers,
                                     List<String> participantIds, List<String> readyParticipantIds,
                                     LocalDateTime createdAt, LocalDateTime startedAt, LocalDateTime endedAt,
                                     LocalDateTime readyStartTime, String winnerId, String loserId) {
        return new Lobby(lobbyId, gameId, externalGameId, hostUserId, name, status, minPlayers, maxPlayers,
                participantIds, readyParticipantIds, createdAt, startedAt, endedAt, readyStartTime, winnerId, loserId);
    }

    public void addParticipant(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (status != LobbyStatus.WAITING && status != LobbyStatus.FULL) {
            throw new IllegalStateException("Cannot join lobby with status: " + status);
        }
        if (participantIds.contains(userId)) {
            throw new IllegalStateException("User is already in the lobby");
        }
        if (participantIds.size() >= maxPlayers) {
            throw new IllegalStateException("Lobby is full");
        }

        participantIds.add(userId);

        if (participantIds.size() == maxPlayers) {
            this.status = LobbyStatus.FULL;
        }
    }

    public boolean removeParticipant(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (!participantIds.contains(userId)) {
            throw new IllegalStateException("User is not in the lobby");
        }
        if (status == LobbyStatus.IN_PROGRESS || status == LobbyStatus.COMPLETED) {
            throw new IllegalStateException("Cannot leave lobby with status: " + status);
        }

        participantIds.remove(userId);
        readyParticipantIds.remove(userId);

        if (Objects.equals(hostUserId, userId)) {
            if (!participantIds.isEmpty()) {
                this.hostUserId = participantIds.getFirst();
                log.info("Host transferred from {} to {}", userId, this.hostUserId);
            } else {
                return true;
            }
        }

        if (status == LobbyStatus.FULL && participantIds.size() < maxPlayers) {
            this.status = LobbyStatus.WAITING;
        }

        return false;
    }

    public void start() {
        if (status != LobbyStatus.FULL && status != LobbyStatus.WAITING) {
            throw new IllegalStateException("Lobby must be FULL or WAITING to start");
        }
        if (participantIds.size() < minPlayers) {
            if (participantIds.size() == 1 && createdAt != null && 
                LocalDateTime.now().isAfter(createdAt.plusSeconds(SINGLE_PLAYER_WAIT_SECONDS))) {
                log.info("Starting single-player AI game for lobby {}", lobbyId.id());
            } else {
                throw new IllegalStateException("Not enough players to start game. Required: " + minPlayers + ", current: " + participantIds.size());
            }
        }

        this.status = LobbyStatus.IN_PROGRESS;
        this.startedAt = LocalDateTime.now();
    }

    public void complete() {
        if (status != LobbyStatus.IN_PROGRESS) {
            throw new IllegalStateException("Lobby must be IN_PROGRESS to complete");
        }

        this.status = LobbyStatus.COMPLETED;
        this.endedAt = LocalDateTime.now();
    }

    public void complete(String winnerId, String loserId) {
        if (status != LobbyStatus.IN_PROGRESS) {
            throw new IllegalStateException("Lobby must be IN_PROGRESS to complete");
        }

        this.status = LobbyStatus.COMPLETED;
        this.endedAt = LocalDateTime.now();
        this.winnerId = winnerId;
        this.loserId = loserId;
        log.info("Lobby {} completed. Winner: {}, Loser: {}", lobbyId.id(), winnerId, loserId);
    }

    public boolean isHost(String userId) {
        return Objects.equals(this.hostUserId, userId);
    }

    public boolean isFull() {
        return participantIds.size() >= maxPlayers;
    }

    public boolean canStart() {
        return participantIds.size() >= minPlayers && participantIds.size() <= maxPlayers;
    }

    public int getCurrentPlayerCount() {
        return participantIds.size();
    }

    public List<String> getParticipantIds() {
        return Collections.unmodifiableList(participantIds);
    }

    public List<String> getReadyParticipantIds() {
        return Collections.unmodifiableList(readyParticipantIds);
    }

    public void markPlayerReady(String userId, boolean ready) {
        if (!participantIds.contains(userId)) {
            throw new IllegalStateException("User is not in the lobby");
        }
        if (status != LobbyStatus.WAITING && status != LobbyStatus.FULL) {
            throw new IllegalStateException("Cannot change ready state with status: " + status);
        }

        if (ready && !readyParticipantIds.contains(userId)) {
            readyParticipantIds.add(userId);
            if (readyStartTime == null && participantIds.size() >= minPlayers) {
                this.readyStartTime = LocalDateTime.now();
            }
        } else if (!ready) {
            readyParticipantIds.remove(userId);
            this.readyStartTime = null;
        }
    }

    public boolean isPlayerReady(String userId) {
        return readyParticipantIds.contains(userId);
    }

    public boolean areAllPlayersReady() {
        return participantIds.size() >= minPlayers && 
               readyParticipantIds.size() == participantIds.size();
    }

    public boolean shouldAutoStart() {
        if (status != LobbyStatus.WAITING && status != LobbyStatus.FULL) {
            return false;
        }
        
        if (createdAt != null && LocalDateTime.now().isAfter(createdAt.plusSeconds(AUTO_START_TIMEOUT_SECONDS))) {
            return true;
        }

        if (participantIds.size() < minPlayers) {
            return false;
        }

        if (areAllPlayersReady()) {
            return true;
        }

        if (readyStartTime != null) {
            return LocalDateTime.now().isAfter(readyStartTime.plusSeconds(AUTO_START_TIMEOUT_SECONDS));
        }

        return false;
    }

    public void updateExternalGameId(String externalGameId) {
        this.externalGameId = externalGameId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Lobby lobby = (Lobby) o;
        return Objects.equals(lobbyId, lobby.lobbyId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lobbyId);
    }
}
