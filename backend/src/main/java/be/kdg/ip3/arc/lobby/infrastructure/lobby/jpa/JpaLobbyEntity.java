package be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa;

import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyId;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

    protected JpaLobbyEntity() {} // for JPA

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
                lobby.getGameId(),
                lobby.getExternalGameId(),
                lobby.getHostUserId(),
                lobby.getName(),
                lobby.getStatus(),
                lobby.getMinPlayers(),
                lobby.getMaxPlayers(),
                new ArrayList<>(lobby.getParticipantIds()),
                new ArrayList<>(lobby.getReadyParticipantIds()),
                lobby.getCreatedAt(),
                lobby.getStartedAt(),
                lobby.getEndedAt(),
                lobby.getReadyStartTime(),
                lobby.getWinnerId(),
                lobby.getLoserId()
        );
    }

    public Lobby toDomain() {
        return Lobby.reconstruct(
                new LobbyId(this.id),
                this.gameId,
                this.externalGameId,
                this.hostUserId,
                this.name,
                this.status,
                this.minPlayers,
                this.maxPlayers,
                new ArrayList<>(this.participantIds),
                new ArrayList<>(this.readyParticipantIds),
                this.createdAt,
                this.startedAt,
                this.endedAt,
                this.readyStartTime,
                this.winnerId,
                this.loserId
        );
    }

}
