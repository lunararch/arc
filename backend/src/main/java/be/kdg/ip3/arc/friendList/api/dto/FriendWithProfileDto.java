package be.kdg.ip3.arc.friendList.api.dto;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import be.kdg.ip3.arc.profile.api.dto.ProfileDto;
import be.kdg.ip3.arc.profile.domain.Profile;

import java.time.LocalDateTime;

public record FriendWithProfileDto(
        String friendshipId,
        FriendshipStatus status,
        ProfileDto friend,
        LocalDateTime createdAt
) {
    public static FriendWithProfileDto from(Friendship friendship, Profile friendProfile) {
        return new FriendWithProfileDto(
                friendship.getId().id(),
                friendship.getStatus(),
                ProfileDto.from(friendProfile),
                friendship.getCreatedAt().dateTime()
        );
    }
}
