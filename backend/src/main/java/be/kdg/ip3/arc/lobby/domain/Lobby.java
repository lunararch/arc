package be.kdg.ip3.arc.lobby.domain;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    private final GameId gameId;
    private GameId externalGameId;
    private final List<ProfileId> participantIds;
    private final String name;
    private LobbyStatus status;
    private final int minPlayers;
    private final int maxPlayers;
    private final List<ProfileId> readyParticipantIds;
    private final ArcDateTime createdAt;
    private ProfileId hostUserId;
    private ArcDateTime startedAt;
    private ArcDateTime endedAt;
    private ArcDateTime readyStartTime;
    private ProfileId winnerId;
    private ProfileId loserId;

    public Lobby(GameId gameId, ProfileId hostUserId, String name, int minPlayers, int maxPlayers) {
        if (gameId == null || gameId.id().isBlank()) {
            throw new IllegalArgumentException("Game ID cannot be null or empty");
        }
        if (hostUserId == null || hostUserId.id().isBlank()) {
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
        this.createdAt = ArcDateTime.now();
        this.readyStartTime = null;
        this.winnerId = null;
        this.loserId = null;
    }

    private Lobby(LobbyId lobbyId, GameId gameId, GameId externalGameId, ProfileId hostUserId, String name,
                  LobbyStatus status, int minPlayers, int maxPlayers,
                  List<ProfileId> participantIds, List<ProfileId> readyParticipantIds,
                  ArcDateTime createdAt, ArcDateTime startedAt, ArcDateTime endedAt,
                  ArcDateTime readyStartTime, ProfileId winnerId, ProfileId loserId) {
        if (createdAt == null) {
            throw new IllegalArgumentException("createdAt cannot be null");
        }
        if (startedAt != null && ArcDateTime.isBefore(startedAt, createdAt)) {
            throw new IllegalArgumentException("startedAt cannot be before createdAt");
        }
        if (endedAt != null && startedAt != null && ArcDateTime.isBefore(endedAt, startedAt)) {
            throw new IllegalArgumentException("endedAt cannot be before startedAt");
        }
        if (endedAt != null && ArcDateTime.isBefore(endedAt, createdAt)) {
            throw new IllegalArgumentException("endedAt cannot be before createdAt");
        }
        if (readyStartTime != null && ArcDateTime.isBefore(readyStartTime, createdAt)) {
            throw new IllegalArgumentException("readyStartTime cannot be before createdAt");
        }

        if (status == LobbyStatus.IN_PROGRESS && startedAt == null) {
            throw new IllegalStateException("Lobby cannot be IN_PROGRESS without startedAt");
        }
        if (status == LobbyStatus.COMPLETED && endedAt == null) {
            throw new IllegalStateException("Lobby cannot be COMPLETED without endedAt");
        }
        if (status == LobbyStatus.COMPLETED && startedAt == null) {
            throw new IllegalStateException("Lobby cannot be COMPLETED without startedAt");
        }

        if (participantIds == null || participantIds.isEmpty()) {
            throw new IllegalArgumentException("Lobby must have at least one participant");
        }
        if (!participantIds.contains(hostUserId)) {
            throw new IllegalArgumentException("Host must be a participant in the lobby");
        }
        if (participantIds.size() > maxPlayers) {
            throw new IllegalArgumentException("Participant count cannot exceed maxPlayers");
        }

        if (readyParticipantIds != null) {
            for (ProfileId readyId : readyParticipantIds) {
                if (!participantIds.contains(readyId)) {
                    throw new IllegalArgumentException("Ready participant must be in participant list");
                }
            }
        }

        if (winnerId != null && !participantIds.contains(winnerId)) {
            throw new IllegalArgumentException("Winner must be a participant in the lobby");
        }
        if (loserId != null && !participantIds.contains(loserId)) {
            throw new IllegalArgumentException("Loser must be a participant in the lobby");
        }
        if (winnerId != null && winnerId.equals(loserId)) {
            throw new IllegalArgumentException("Winner and loser cannot be the same player");
        }
        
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

    public static Lobby reconstruct(LobbyId lobbyId, GameId gameId, GameId externalGameId, ProfileId hostUserId, String name,
                                    LobbyStatus status, int minPlayers, int maxPlayers,
                                    List<ProfileId> participantIds, List<ProfileId> readyParticipantIds,
                                    ArcDateTime createdAt, ArcDateTime startedAt, ArcDateTime endedAt,
                                    ArcDateTime readyStartTime, ProfileId winnerId, ProfileId loserId) {
        return new Lobby(lobbyId, gameId, externalGameId, hostUserId, name, status, minPlayers, maxPlayers,
                participantIds, readyParticipantIds, createdAt, startedAt, endedAt, readyStartTime, winnerId, loserId);
    }

    public void addParticipant(ProfileId userId) {
        if (userId == null || userId.toString().isBlank()) {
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

    public boolean removeParticipant(ProfileId userId) {
        if (userId == null || userId.toString().isBlank()) {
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
        if (startedAt != null) {
            throw new IllegalStateException("Lobby has already been started");
        }
        if (participantIds.size() < minPlayers) {
            if (participantIds.size() == 1 && createdAt != null &&
                    ArcDateTime.isAfter(ArcDateTime.now(), ArcDateTime.addSeconds(createdAt, SINGLE_PLAYER_WAIT_SECONDS))) {
                log.info("Starting single-player AI game for lobby {}", lobbyId.id());
            } else {
                throw new IllegalStateException("Not enough players to start game. Required: " + minPlayers + ", current: " + participantIds.size());
            }
        }

        ArcDateTime now = ArcDateTime.now();
        if (ArcDateTime.isBefore(now, createdAt)) {
            throw new IllegalStateException("Cannot start lobby before it was created");
        }

        this.status = LobbyStatus.IN_PROGRESS;
        this.startedAt = now;
    }

    public void startByHost(ProfileId userId) {
        if (isNotHost(userId)) {
            throw new IllegalStateException("Only the host can start the game");
        }
        start();
    }

    public void complete() {
        if (status != LobbyStatus.IN_PROGRESS) {
            throw new IllegalStateException("Lobby must be IN_PROGRESS to complete");
        }
        if (startedAt == null) {
            throw new IllegalStateException("Cannot complete a lobby that hasn't been started");
        }
        if (endedAt != null) {
            throw new IllegalStateException("Lobby has already been completed");
        }

        ArcDateTime now = ArcDateTime.now();
        if (ArcDateTime.isBefore(now, startedAt)) {
            throw new IllegalStateException("Cannot complete lobby before it was started");
        }

        this.status = LobbyStatus.COMPLETED;
        this.endedAt = now;
    }

    public void complete(ProfileId winnerId, ProfileId loserId) {
        if (status != LobbyStatus.IN_PROGRESS) {
            throw new IllegalStateException("Lobby must be IN_PROGRESS to complete");
        }
        if (startedAt == null) {
            throw new IllegalStateException("Cannot complete a lobby that hasn't been started");
        }
        if (endedAt != null) {
            throw new IllegalStateException("Lobby has already been completed");
        }
        if (winnerId != null && !participantIds.contains(winnerId)) {
            throw new IllegalArgumentException("Winner must be a participant in the lobby");
        }
        if (loserId != null && !participantIds.contains(loserId)) {
            throw new IllegalArgumentException("Loser must be a participant in the lobby");
        }
        if (winnerId != null && winnerId.equals(loserId)) {
            throw new IllegalArgumentException("Winner and loser cannot be the same player");
        }

        ArcDateTime now = ArcDateTime.now();
        if (ArcDateTime.isBefore(now, startedAt)) {
            throw new IllegalStateException("Cannot complete lobby before it was started");
        }

        this.status = LobbyStatus.COMPLETED;
        this.endedAt = now;
        this.winnerId = winnerId;
        this.loserId = loserId;
        log.info("Lobby {} completed. Winner: {}, Loser: {}", lobbyId.id(), winnerId, loserId);
    }

    public boolean isNotHost(ProfileId userId) {
        return !Objects.equals(this.hostUserId, userId);
    }

    public void validateCanBeDeleted(ProfileId userId) {
        if (isNotHost(userId)) {
            throw new IllegalStateException("Only the host can delete the lobby");
        }
        if (status == LobbyStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot delete a lobby that is in progress");
        }
    }

    public int getCurrentPlayerCount() {
        return participantIds.size();
    }

    public List<ProfileId> getParticipantIds() {
        return Collections.unmodifiableList(participantIds);
    }

    public List<ProfileId> getReadyParticipantIds() {
        return Collections.unmodifiableList(readyParticipantIds);
    }

    public void markPlayerReady(ProfileId userId, boolean ready) {
        if (!participantIds.contains(userId)) {
            throw new IllegalStateException("User is not in the lobby");
        }
        if (status != LobbyStatus.WAITING && status != LobbyStatus.FULL) {
            throw new IllegalStateException("Cannot change ready state with status: " + status);
        }

        if (ready && !readyParticipantIds.contains(userId)) {
            readyParticipantIds.add(userId);
            if (readyStartTime == null && participantIds.size() >= minPlayers) {
                ArcDateTime now = ArcDateTime.now();
                if (ArcDateTime.isBefore(now, createdAt)) {
                    throw new IllegalStateException("Cannot set ready time before lobby was created");
                }
                this.readyStartTime = now;
            }
        } else if (!ready) {
            readyParticipantIds.remove(userId);
            this.readyStartTime = null;
        }
    }

    public boolean isPlayerReady(ProfileId userId) {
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

        if (createdAt != null && ArcDateTime.isAfter(createdAt, ArcDateTime.addSeconds(ArcDateTime.now(), SINGLE_PLAYER_WAIT_SECONDS))) {
            return true;
        }

        if (participantIds.size() < minPlayers) {
            return false;
        }

        if (areAllPlayersReady()) {
            return true;
        }

        if (readyStartTime != null) {
            return ArcDateTime.isAfter(ArcDateTime.now(), ArcDateTime.addSeconds(readyStartTime, AUTO_START_TIMEOUT_SECONDS));
        }

        return false;
    }

    public void updateExternalGameId(GameId externalGameId) {
        if (externalGameId == null || externalGameId.id().isBlank()) {
            throw new IllegalArgumentException("External game ID cannot be null or empty");
        }
        if (this.externalGameId != null) {
            throw new IllegalStateException("External game ID has already been set");
        }
        if (status != LobbyStatus.IN_PROGRESS && status != LobbyStatus.WAITING && status != LobbyStatus.FULL) {
            throw new IllegalStateException("Cannot set external game ID with status: " + status);
        }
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
