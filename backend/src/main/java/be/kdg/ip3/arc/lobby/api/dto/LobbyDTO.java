package be.kdg.ip3.arc.lobby.api.dto;

import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyStatus;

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
                lobby.getGameId(),
                lobby.getExternalGameId(),
                lobby.getHostUserId(),
                lobby.getName(),
                lobby.getStatus(),
                lobby.getMinPlayers(),
                lobby.getMaxPlayers(),
                lobby.getCurrentPlayerCount(),
                lobby.getParticipantIds(),
                lobby.getReadyParticipantIds(),
                lobby.getCreatedAt(),
                lobby.getStartedAt(),
                lobby.getEndedAt(),
                lobby.getReadyStartTime(),
                lobby.areAllPlayersReady(),
                lobby.shouldAutoStart(),
                lobby.getWinnerId(),
                lobby.getLoserId(),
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
