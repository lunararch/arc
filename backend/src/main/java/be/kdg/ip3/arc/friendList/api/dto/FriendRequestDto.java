package be.kdg.ip3.arc.friendList.api.dto;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.profile.api.dto.ProfileDto;
import be.kdg.ip3.arc.profile.domain.Profile;

import java.time.LocalDateTime;

public record FriendRequestDto(
        String friendshipId,
        ProfileDto requester,
        LocalDateTime createdAt
) {
    public static FriendRequestDto from(Friendship friendship, Profile requesterProfile) {
        return new FriendRequestDto(
                friendship.getId().id(),
                ProfileDto.from(requesterProfile),
                friendship.getCreatedAt().dateTime()
        );
    }
}
