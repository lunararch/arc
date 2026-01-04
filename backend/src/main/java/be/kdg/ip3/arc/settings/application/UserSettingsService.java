package be.kdg.ip3.arc.settings.application;

import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.settings.domain.UserSettings;
import be.kdg.ip3.arc.settings.domain.UserSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserSettingsService {

    private final UserSettingsRepository settingsRepository;
    private final ProfileFacade profileFacade;

    public UserSettingsService(UserSettingsRepository settingsRepository, ProfileFacade profileFacade) {
        this.settingsRepository = settingsRepository;
        this.profileFacade = profileFacade;
    }

    public UserSettings getCurrentUserSettings() {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId profileId = currentProfile.getId();
        
        return settingsRepository.findByProfileId(profileId)
                .orElseGet(() -> {
                    UserSettings defaultSettings = new UserSettings(profileId);
                    defaultSettings.updatePrivacySettings(
                            currentProfile.isBioPublic(),
                            currentProfile.isStatisticsPublic(),
                            currentProfile.isAchievementsPublic()
                    );
                    return settingsRepository.save(defaultSettings);
                });
    }

    public UserSettings updatePrivacySettings(boolean bioPublic, boolean statisticsPublic, boolean achievementsPublic) {
        UserSettings settings = getCurrentUserSettings();
        settings.updatePrivacySettings(bioPublic, statisticsPublic, achievementsPublic);
        return settingsRepository.save(settings);
    }

    public UserSettings updateNotificationSettings(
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
        UserSettings settings = getCurrentUserSettings();
        settings.updateNotificationSettings(
                notificationsEnabled,
                gameNotifications,
                achievementNotifications,
                socialNotifications,
                chatNotifications,
                notifyGameStarted,
                notifyGameEnded,
                notifyYourTurn,
                notifyFriendRequests,
                notifyFriendAccepted
        );
        return settingsRepository.save(settings);
    }

    public UserSettings updateAllSettings(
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
        UserSettings settings = getCurrentUserSettings();
        settings.updateAll(
                bioPublic,
                statisticsPublic,
                achievementsPublic,
                notificationsEnabled,
                gameNotifications,
                achievementNotifications,
                socialNotifications,
                chatNotifications,
                notifyGameStarted,
                notifyGameEnded,
                notifyYourTurn,
                notifyFriendRequests,
                notifyFriendAccepted
        );
        return settingsRepository.save(settings);
    }
}
