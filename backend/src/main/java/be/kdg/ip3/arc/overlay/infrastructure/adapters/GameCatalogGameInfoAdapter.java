package be.kdg.ip3.arc.overlay.infrastructure.adapters;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameId;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyRepository;
import be.kdg.ip3.arc.overlay.application.ports.GameInfoProvider;
import be.kdg.ip3.arc.overlay.domain.gameinfo.OverlayGameInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class GameCatalogGameInfoAdapter implements GameInfoProvider {
    private static final Logger log = LoggerFactory.getLogger(GameCatalogGameInfoAdapter.class);

    private final GameRepository gameRepository;
    private final LobbyRepository lobbyRepository;

    public GameCatalogGameInfoAdapter(GameRepository gameRepository, LobbyRepository lobbyRepository) {
        this.gameRepository = gameRepository;
        this.lobbyRepository = lobbyRepository;
    }

    @Override
    public Optional<OverlayGameInfo> getGameInfo(String gameId) {
        log.debug("Fetching game info for gameId: {}", gameId);
        
        return gameRepository.findById(GameId.of(gameId))
                .map(game -> new OverlayGameInfo(
                        game.getGameId().value(),
                        game.getName(),
                        game.getIconUrl(),
                        null,
                        null,
                        null,
                        0,
                        0
                ));
    }

    @Override
    public Optional<OverlayGameInfo> getGameInfoWithLobby(String gameId, String lobbyId) {
        log.debug("Fetching game info for gameId: {} with lobbyId: {}", gameId, lobbyId);
        
        Optional<Game> gameOptional = gameRepository.findById(GameId.of(gameId));
        if (gameOptional.isEmpty()) {
            return Optional.empty();
        }

        Game game = gameOptional.get();
        Optional<Lobby> lobbyOptional = lobbyRepository.findById(lobbyId);

        if (lobbyOptional.isEmpty()) {
            return Optional.of(new OverlayGameInfo(
                    game.getGameId().value(),
                    game.getName(),
                    game.getIconUrl(),
                    null,
                    null,
                    null,
                    0,
                    0
            ));
        }

        Lobby lobby = lobbyOptional.get();
        return Optional.of(new OverlayGameInfo(
                game.getGameId().value(),
                game.getName(),
                game.getIconUrl(),
                lobby.getLobbyId().id(),
                lobby.getName(),
                lobby.getStartedAt(),
                lobby.getCurrentPlayerCount(),
                lobby.getMaxPlayers()
        ));
    }
}
