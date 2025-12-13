package be.kdg.ip3.arc.lobby.shared;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.List;

public interface LobbyFacade {

    Lobby createLobby(ProfileId hostUserId, GameId gameId, String name, int minPlayers, int maxPlayers);

    Lobby getLobby(LobbyId lobbyId);

    Lobby getLobbyById(LobbyId lobbyId);

    List<Lobby> getLobbiesForGame(GameId gameId, LobbyStatus status);

    Lobby completeLobby(LobbyId lobbyId);

    Lobby completeLobby(LobbyId lobbyId, ProfileId winnerId, ProfileId loserId);

    Lobby updateExternalGameId(LobbyId lobbyId, GameId externalGameId);

    Lobby getLobbyByExternalGameId(GameId externalGameId);

    Lobby findRecentCompletedLobbyByPlayers(List<ProfileId> playerIds);
    
    int countPlayersInGame(GameId gameId);
}
