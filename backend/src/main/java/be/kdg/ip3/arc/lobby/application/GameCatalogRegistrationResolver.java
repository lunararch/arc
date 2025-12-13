package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.gamecatalog.shared.GameCatalogFacade;
import org.springframework.stereotype.Component;

@Component
public class GameCatalogRegistrationResolver implements GameRegistrationResolver {
    private final GameCatalogFacade gameCatalogFacade;

    public GameCatalogRegistrationResolver(GameCatalogFacade gameCatalogFacade) {
        this.gameCatalogFacade = gameCatalogFacade;
    }

    @Override
    public String resolve(String gameType) {
        String mapped = mapGameTypeToName(gameType);
        return gameCatalogFacade.findGameIdByNameIgnoreCase(mapped).orElse("REMATCH");
    }

    private String mapGameTypeToName(String gameType) {
        return switch (gameType.toLowerCase()) {
            case "tictactoe" -> "Tic-Tac-Toe";
            default -> gameType;
        };
    }
}
