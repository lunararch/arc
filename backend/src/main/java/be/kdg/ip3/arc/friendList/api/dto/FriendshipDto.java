package be.kdg.ip3.arc.friendList.api.dto;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;

import java.time.LocalDateTime;

public record FriendshipDto(
        String id,
        String requesterId,
        String addresseeId,
        FriendshipStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static FriendshipDto from(Friendship friendship) {
        return new FriendshipDto(
                friendship.getId().id(),
                friendship.getRequesterId().id(),
                friendship.getAddresseeId().id(),
                friendship.getStatus(),
                friendship.getCreatedAt().dateTime(),
                friendship.getUpdatedAt().dateTime()
        );
    }
}
