package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LobbyQueryService {
    
    private static final Logger log = LoggerFactory.getLogger(LobbyQueryService.class);
    private final LobbyFacade lobbyFacade;
    private final ProfileFacade profileFacade;

    public LobbyQueryService(LobbyFacade lobbyFacade, ProfileFacade profileFacade) {
        this.lobbyFacade = lobbyFacade;
        this.profileFacade = profileFacade;
    }

    public List<Lobby> getLobbiesForGame(GameId gameId, LobbyStatus status) {
        return lobbyFacade.getLobbiesForGame(gameId, status);
    }

    public Lobby getLobby(LobbyId lobbyId) {
        return lobbyFacade.getLobby(lobbyId);
    }

    public Map<String, String> getPlayerNames(Lobby lobby) {
        Map<String, String> playerNames = new HashMap<>();
        
        if (lobby.getWinnerId() != null) {
            String winnerName = resolvePlayerName(lobby.getWinnerId(), "winner");
            if (winnerName != null) {
                playerNames.put("winnerName", winnerName);
            }
        }
        
        if (lobby.getLoserId() != null) {
            String loserName = resolvePlayerName(lobby.getLoserId(), "loser");
            if (loserName != null) {
                playerNames.put("loserName", loserName);
            }
        }
        
        return playerNames;
    }

    private String resolvePlayerName(ProfileId playerId, String role) {
        if (playerId == null) {
            return null;
        }
        
        // Handle AI players specially - they don't have profiles
        if (playerId.id().equalsIgnoreCase("AI")) {
            return "AI";
        }
        
        try {
            Profile profile = profileFacade.getProfileById(playerId);
            return profile.getDisplayName() != null 
                ? profile.getDisplayName() 
                : profile.getUsername();
        } catch (Exception e) {
            log.warn("Could not fetch {} profile for id {}: {}", role, playerId, e.getMessage());
            return null;
        }
    }
}
