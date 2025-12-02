package be.kdg.ip3.arc.friendList.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public enum FriendshipStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    BLOCKED
}
