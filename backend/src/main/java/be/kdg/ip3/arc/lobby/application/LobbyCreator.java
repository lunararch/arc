package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.lobby.api.dto.CreateLobbyRequest;
import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LobbyCreator {
    private final LobbyService lobbyService;

    public LobbyCreator(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    public Lobby createRematchLobby(String platformGameId, String externalGameId, List<String> playerIds) {
        String host = (playerIds != null && !playerIds.isEmpty()) ? playerIds.getFirst() : "system";
        CreateLobbyRequest req = new CreateLobbyRequest(platformGameId, "Rematch - " + externalGameId, 2, 2);
        Lobby created = lobbyService.createLobby(host, req);

        lobbyService.setExternalGameId(created.getLobbyId().id(), externalGameId);

        int added = 1;
        if (playerIds != null) {
            for (String pid : playerIds) {
                if (pid == null) continue;
                if (pid.equals(created.getHostUserId())) continue;
                try {
                    lobbyService.joinLobby(created.getLobbyId().id(), pid);
                    added++;
                } catch (Exception ignored) {
                }
            }
        }

        if (added >= 2) {
            try {
                lobbyService.startGame(created.getLobbyId().id(), created.getHostUserId());
            } catch (Exception ignored) {
            }
        }

        return created;
    }
}
