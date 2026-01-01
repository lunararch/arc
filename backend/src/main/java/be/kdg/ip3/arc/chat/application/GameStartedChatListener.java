package be.kdg.ip3.arc.chat.application;

import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.messaging.events.GameStartedEvent;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;


@Component
public class GameStartedChatListener {

    private static final Logger log = LoggerFactory.getLogger(GameStartedChatListener.class);

    private final ChatFacade chatFacade;
    private final LobbyFacade lobbyFacade;
    private final ProfileFacade profileFacade;

    public GameStartedChatListener(ChatFacade chatFacade, LobbyFacade lobbyFacade, ProfileFacade profileFacade) {
        this.chatFacade = chatFacade;
        this.lobbyFacade = lobbyFacade;
        this.profileFacade = profileFacade;
    }

    @EventListener
    public void onGameStarted(GameStartedEvent event) {
        if (event == null || event.getGameId() == null) {
            log.debug("Received null or invalid GameStartedEvent, skipping chat room creation");
            return;
        }

        String gameId = event.getGameId();

        if (gameId.startsWith("lobby-")) {
            LobbyId lobbyId = LobbyId.of(gameId);
            createChatRoomForLobby(lobbyId);
        }
    }

    private void createChatRoomForLobby(LobbyId lobbyId) {
        try {
            Lobby lobby = lobbyFacade.getLobbyById(lobbyId);
            if (lobby == null) {
                log.debug("Lobby {} not found, skipping chat room creation", lobbyId);
                return;
            }

            Set<ProfileId> lobbyParticipantIds = new HashSet<>(lobby.getHumanParticipants());

            if (lobbyParticipantIds.size() <= 1) {
                log.debug("Lobby {} has {} or fewer human participants, skipping chat room creation",
                        lobbyId, lobbyParticipantIds.size());
                return;
            }

            Set<ProfileId> keycloakIds = new HashSet<>();
            for (ProfileId profileId : lobbyParticipantIds) {
                try {
                    var profile = profileFacade.getProfileById(profileId);
                    if (profile != null && profile.getKeycloakId() != null) {
                        keycloakIds.add(ProfileId.of(profile.getKeycloakId()));
                    }
                } catch (Exception e) {
                    log.warn("Failed to get profile for participant {}: {}", profileId, e.getMessage());
                }
            }

            if (keycloakIds.size() <= 1) {
                log.debug("Lobby {} has {} or fewer valid participants after profile lookup",
                        lobbyId, keycloakIds.size());
                return;
            }

            String chatRoomName = lobby.getName() + " Chat";
            chatFacade.createGameChatRoom(lobbyId, chatRoomName, keycloakIds);

            log.info("Created chat room for lobby {} with {} participants (Keycloak IDs)",
                    lobbyId, keycloakIds.size());
        } catch (Exception e) {
            log.warn("Failed to create chat room for lobby {}: {}",
                    lobbyId, e.getMessage());
        }
    }
}
