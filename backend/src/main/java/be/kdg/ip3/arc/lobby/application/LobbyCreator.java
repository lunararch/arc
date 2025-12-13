package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LobbyCreator {
    private final LobbyService lobbyService;

    public LobbyCreator(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    public Lobby createRematchLobby(GameId platformGameId, String externalGameId, List<ProfileId> playerIds) {
        ProfileId host = (playerIds != null && !playerIds.isEmpty()) ? playerIds.getFirst() : null;
        String lobbyName = "Rematch - " + externalGameId;
        Lobby created = lobbyService.createLobby(host, platformGameId, lobbyName, 2, 2);

        lobbyService.updateExternalGameId(created.getLobbyId(), GameId.of(externalGameId));

        int added = 1;
        if (playerIds != null) {
            for (ProfileId pid : playerIds) {
                if (pid == null) continue;
                if (pid.equals(created.getHostUserId())) continue;
                try {
                    lobbyService.joinLobby(created.getLobbyId(), pid);
                    added++;
                } catch (Exception ignored) {
                }
            }
        }

        if (added >= 2) {
            try {
                lobbyService.startGame(created.getLobbyId(), created.getHostUserId());
            } catch (Exception ignored) {
            }
        }

        return created;
    }
}
