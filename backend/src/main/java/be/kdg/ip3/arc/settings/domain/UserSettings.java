package be.kdg.ip3.arc.settings.domain;

import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.settings.shared.UserSettingsId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

@Getter
@AggregateRoot
public class UserSettings {

    private final UserSettingsId id;
    private final ProfileId profileId;
    
    private boolean bioPublic;
    private boolean statisticsPublic;
    private boolean achievementsPublic;
    
    private boolean notificationsEnabled;
    
    private boolean gameNotifications;
    private boolean achievementNotifications;
    private boolean socialNotifications;
    private boolean chatNotifications;
    
    private boolean notifyGameStarted;
    private boolean notifyGameEnded;
    private boolean notifyYourTurn;
    private boolean notifyFriendRequests;
    private boolean notifyFriendAccepted;
    
    private final ArcDateTime createdAt;
    private ArcDateTime updatedAt;

    public UserSettings(ProfileId profileId) {
        this.id = UserSettingsId.generate();
        this.profileId = profileId;
        
        this.bioPublic = true;
        this.statisticsPublic = true;
        this.achievementsPublic = true;
        
        this.notificationsEnabled = true;
        this.gameNotifications = true;
        this.achievementNotifications = true;
        this.socialNotifications = true;
        this.chatNotifications = true;
        this.notifyGameStarted = true;
        this.notifyGameEnded = true;
        this.notifyYourTurn = true;
        this.notifyFriendRequests = true;
        this.notifyFriendAccepted = true;
        
        this.createdAt = ArcDateTime.now();
        this.updatedAt = ArcDateTime.now();
    }

    private UserSettings(
            UserSettingsId id,
            ProfileId profileId,
            boolean bioPublic,
            boolean statisticsPublic,
            boolean achievementsPublic,
            boolean notificationsEnabled,
            boolean gameNotifications,
            boolean achievementNotifications,
            boolean socialNotifications,
            boolean chatNotifications,
            boolean notifyGameStarted,
            boolean notifyGameEnded,
            boolean notifyYourTurn,
            boolean notifyFriendRequests,
            boolean notifyFriendAccepted,
            ArcDateTime createdAt,
            ArcDateTime updatedAt
    ) {
        this.id = id;
        this.profileId = profileId;
        this.bioPublic = bioPublic;
        this.statisticsPublic = statisticsPublic;
        this.achievementsPublic = achievementsPublic;
        this.notificationsEnabled = notificationsEnabled;
        this.gameNotifications = gameNotifications;
        this.achievementNotifications = achievementNotifications;
        this.socialNotifications = socialNotifications;
        this.chatNotifications = chatNotifications;
        this.notifyGameStarted = notifyGameStarted;
        this.notifyGameEnded = notifyGameEnded;
        this.notifyYourTurn = notifyYourTurn;
        this.notifyFriendRequests = notifyFriendRequests;
        this.notifyFriendAccepted = notifyFriendAccepted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static UserSettings reconstruct(
            UserSettingsId id,
            ProfileId profileId,
            boolean bioPublic,
            boolean statisticsPublic,
            boolean achievementsPublic,
            boolean notificationsEnabled,
            boolean gameNotifications,
            boolean achievementNotifications,
            boolean socialNotifications,
            boolean chatNotifications,
            boolean notifyGameStarted,
            boolean notifyGameEnded,
            boolean notifyYourTurn,
            boolean notifyFriendRequests,
            boolean notifyFriendAccepted,
            ArcDateTime createdAt,
            ArcDateTime updatedAt
    ) {
        return new UserSettings(
                id, profileId,
                bioPublic, statisticsPublic, achievementsPublic,
                notificationsEnabled, gameNotifications, achievementNotifications,
                socialNotifications, chatNotifications,
                notifyGameStarted, notifyGameEnded, notifyYourTurn,
                notifyFriendRequests, notifyFriendAccepted,
                createdAt, updatedAt
        );
    }

    public void updatePrivacySettings(boolean bioPublic, boolean statisticsPublic, boolean achievementsPublic) {
        this.bioPublic = bioPublic;
        this.statisticsPublic = statisticsPublic;
        this.achievementsPublic = achievementsPublic;
        touch();
    }

    public void updateNotificationSettings(
            boolean notificationsEnabled,
            boolean gameNotifications,
            boolean achievementNotifications,
            boolean socialNotifications,
            boolean chatNotifications,
            boolean notifyGameStarted,
            boolean notifyGameEnded,
            boolean notifyYourTurn,
            boolean notifyFriendRequests,
            boolean notifyFriendAccepted
    ) {
        this.notificationsEnabled = notificationsEnabled;
        this.gameNotifications = gameNotifications;
        this.achievementNotifications = achievementNotifications;
        this.socialNotifications = socialNotifications;
        this.chatNotifications = chatNotifications;
        this.notifyGameStarted = notifyGameStarted;
        this.notifyGameEnded = notifyGameEnded;
        this.notifyYourTurn = notifyYourTurn;
        this.notifyFriendRequests = notifyFriendRequests;
        this.notifyFriendAccepted = notifyFriendAccepted;
        touch();
    }

    public void updateAll(
            boolean bioPublic,
            boolean statisticsPublic,
            boolean achievementsPublic,
            boolean notificationsEnabled,
            boolean gameNotifications,
            boolean achievementNotifications,
            boolean socialNotifications,
            boolean chatNotifications,
            boolean notifyGameStarted,
            boolean notifyGameEnded,
            boolean notifyYourTurn,
            boolean notifyFriendRequests,
            boolean notifyFriendAccepted
    ) {
        updatePrivacySettings(bioPublic, statisticsPublic, achievementsPublic);
        updateNotificationSettings(
                notificationsEnabled, gameNotifications, achievementNotifications,
                socialNotifications, chatNotifications,
                notifyGameStarted, notifyGameEnded, notifyYourTurn,
                notifyFriendRequests, notifyFriendAccepted
        );
    }

    private void touch() {
        this.updatedAt = ArcDateTime.now();
    }
}
