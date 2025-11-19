package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyStatus;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LobbyQueryService {
    
    private static final Logger log = LoggerFactory.getLogger(LobbyQueryService.class);
    private final LobbyService lobbyService;
    private final ProfileService profileService;

    public LobbyQueryService(LobbyService lobbyService, ProfileService profileService) {
        this.lobbyService = lobbyService;
        this.profileService = profileService;
    }

    public List<Lobby> getLobbiesForGame(String gameId, LobbyStatus status) {
        return lobbyService.getLobbiesForGame(gameId, status);
    }

    public Lobby getLobby(String lobbyId) {
        return lobbyService.getLobby(lobbyId);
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

    private String resolvePlayerName(String playerId, String role) {
        if (playerId == null) {
            return null;
        }
        
        try {
            Profile profile = profileService.getProfileById(playerId);
            return profile.getDisplayName() != null 
                ? profile.getDisplayName() 
                : profile.getUsername();
        } catch (Exception e) {
            log.warn("Could not fetch {} profile for id {}: {}", role, playerId, e.getMessage());
            return null;
        }
    }
}
