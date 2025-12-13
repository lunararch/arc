package be.kdg.ip3.arc.friendList.api.dto;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.profile.api.dto.ProfileDto;
import be.kdg.ip3.arc.profile.domain.Profile;

import java.time.LocalDateTime;

public record SentFriendRequestDto(
        String friendshipId,
        ProfileDto addressee,
        LocalDateTime createdAt
) {
    public static SentFriendRequestDto from(Friendship friendship, Profile addresseeProfile) {
        return new SentFriendRequestDto(
                friendship.getId().id(),
                ProfileDto.from(addresseeProfile),
                friendship.getCreatedAt().dateTime()
        );
    }
}
