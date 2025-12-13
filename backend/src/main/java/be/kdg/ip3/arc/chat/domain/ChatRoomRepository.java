package be.kdg.ip3.arc.chat.domain;

import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository {

    ChatRoom save(ChatRoom chatRoom);

    Optional<ChatRoom> findById(ChatRoomId id);

    Optional<ChatRoom> findByLobbyId(LobbyId gameSessionId);

    List<ChatRoom> findByParticipantId(ProfileId participantId);

    Optional<ChatRoom> findDirectChatBetween(ProfileId user1Id, ProfileId user2Id);

    void delete(ChatRoom chatRoom);

    boolean existsById(ChatRoomId id);
}
