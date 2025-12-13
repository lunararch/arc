package be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "lobbies")
public class JpaLobbyEntity {

    @Id
    @Column(name = "lobby_id", length = 50)
    private String id;

    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(name = "external_game_id")
    private String externalGameId;

    @Column(name = "host_user_id", nullable = false)
    private String hostUserId;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LobbyStatus status;

    @Column(name = "min_players", nullable = false)
    private int minPlayers;

    @Column(name = "max_players", nullable = false)
    private int maxPlayers;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "lobby_participants", joinColumns = @JoinColumn(name = "lobby_id"))
    @Column(name = "user_id")
    private List<String> participantIds = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "lobby_ready_participants", joinColumns = @JoinColumn(name = "lobby_id"))
    @Column(name = "user_id")
    private List<String> readyParticipantIds = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "ready_start_time")
    private LocalDateTime readyStartTime;

    @Column(name = "winner_id")
    private String winnerId;

    @Column(name = "loser_id")
    private String loserId;

    protected JpaLobbyEntity() {
    } // for JPA

    public JpaLobbyEntity(String id, String gameId, String externalGameId, String hostUserId, String name, LobbyStatus status,
                          int minPlayers, int maxPlayers, List<String> participantIds,
                          List<String> readyParticipantIds, LocalDateTime createdAt,
                          LocalDateTime startedAt, LocalDateTime endedAt, LocalDateTime readyStartTime,
                          String winnerId, String loserId) {
        this.id = id;
        this.gameId = gameId;
        this.externalGameId = externalGameId;
        this.hostUserId = hostUserId;
        this.name = name;
        this.status = status;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.participantIds = participantIds;
        this.readyParticipantIds = readyParticipantIds;
        this.createdAt = createdAt;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.readyStartTime = readyStartTime;
        this.winnerId = winnerId;
        this.loserId = loserId;
    }

    public static JpaLobbyEntity fromDomain(Lobby lobby) {
        return new JpaLobbyEntity(
                lobby.getLobbyId().id(),
                lobby.getGameId().id(),
                lobby.getExternalGameId().id(),
                lobby.getHostUserId().id(),
                lobby.getName(),
                lobby.getStatus(),
                lobby.getMinPlayers(),
                lobby.getMaxPlayers(),
                new ArrayList<>(lobby.getParticipantIds().stream().map(String::valueOf).toList()),
                new ArrayList<>(lobby.getReadyParticipantIds().stream().map(String::valueOf).toList()),
                lobby.getCreatedAt().dateTime(),
                lobby.getStartedAt() != null ? lobby.getStartedAt().dateTime() : null,
                lobby.getEndedAt() != null ? lobby.getEndedAt().dateTime() : null,
                lobby.getReadyStartTime() != null ? lobby.getReadyStartTime().dateTime() : null,
                lobby.getWinnerId() != null ? lobby.getWinnerId().id() : null,
                lobby.getLoserId() != null ? lobby.getLoserId().id() : null
        );
    }

    public Lobby toDomain() {
        return Lobby.reconstruct(
                LobbyId.of(this.id),
                GameId.of(this.gameId),
                GameId.of(this.externalGameId),
                ProfileId.of(this.hostUserId),
                this.name,
                this.status,
                this.minPlayers,
                this.maxPlayers,
                new ArrayList<>(this.participantIds.stream().map(ProfileId::of).toList()),
                new ArrayList<>(this.readyParticipantIds.stream().map(ProfileId::of).toList()),
                ArcDateTime.of(this.createdAt),
                this.startedAt != null ? ArcDateTime.of(this.startedAt) : null,
                this.endedAt != null ? ArcDateTime.of(this.endedAt) : null,
                this.readyStartTime != null ? ArcDateTime.of(this.readyStartTime) : null,
                this.winnerId != null ? ProfileId.of(this.winnerId) : null,
                this.loserId != null ? ProfileId.of(this.loserId) : null
        );
    }

}
