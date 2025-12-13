package be.kdg.ip3.arc.lobby.api.dto;

import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.time.LocalDateTime;
import java.util.List;

public record LobbyDTO(
        String lobbyId,
        String gameId,
        String externalGameId,
        String hostUserId,
        String name,
        LobbyStatus status,
        int minPlayers,
        int maxPlayers,
        int currentPlayers,
        List<String> participantIds,
        List<String> readyParticipantIds,
        LocalDateTime createdAt,
        LocalDateTime startedAt,
        LocalDateTime endedAt,
        LocalDateTime readyStartTime,
        boolean allPlayersReady,
        boolean canAutoStart,
        String winnerId,
        String loserId,
        String winnerName,
        String loserName
) {
    public static LobbyDTO from(Lobby lobby) {
        return new LobbyDTO(
                lobby.getLobbyId().id(),
                lobby.getGameId().id(),
                lobby.getExternalGameId().id(),
                lobby.getHostUserId().id(),
                lobby.getName(),
                lobby.getStatus(),
                lobby.getMinPlayers(),
                lobby.getMaxPlayers(),
                lobby.getCurrentPlayerCount(),
                lobby.getParticipantIds().stream().map(ProfileId::id).toList(),
                lobby.getReadyParticipantIds().stream().map(ProfileId::id).toList(),
                lobby.getCreatedAt().dateTime(),
                lobby.getStartedAt() != null ? lobby.getStartedAt().dateTime() : null,
                lobby.getEndedAt() != null ? lobby.getEndedAt().dateTime() : null,
                lobby.getReadyStartTime() != null ? lobby.getReadyStartTime().dateTime() : null,
                lobby.areAllPlayersReady(),
                lobby.shouldAutoStart(),
                lobby.getWinnerId() != null ? lobby.getWinnerId().id() : null,
                lobby.getLoserId() != null ? lobby.getLoserId().id() : null,
                null,
                null
        );
    }
    
    public LobbyDTO withPlayerNames(String winnerName, String loserName) {
        return new LobbyDTO(
                lobbyId, gameId, externalGameId, hostUserId, name, status, minPlayers, maxPlayers,
                currentPlayers, participantIds, readyParticipantIds, createdAt,
                startedAt, endedAt, readyStartTime, allPlayersReady, canAutoStart,
                winnerId, loserId, winnerName, loserName
        );
    }
}
