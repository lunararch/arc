package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class GameCatalogRegistrationResolver implements GameRegistrationResolver {
    private final GameCatalogService gameCatalogService;

    public GameCatalogRegistrationResolver(GameCatalogService gameCatalogService) {
        this.gameCatalogService = gameCatalogService;
    }

    @Override
    public String resolve(String gameType) {
        String mapped = mapGameTypeToName(gameType);
        return gameCatalogService.findGameIdByNameIgnoreCase(mapped).orElse("REMATCH");
    }

    private String mapGameTypeToName(String gameType) {
        return switch (gameType.toLowerCase()) {
            case "tictactoe" -> "Tic-Tac-Toe";
            case "showcase" -> "Showcase Game";
            default -> gameType;
        };
    }
}
