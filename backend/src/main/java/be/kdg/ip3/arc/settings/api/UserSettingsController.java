package be.kdg.ip3.arc.settings.api;

import be.kdg.ip3.arc.settings.api.dto.*;
import be.kdg.ip3.arc.settings.application.UserSettingsService;
import be.kdg.ip3.arc.settings.domain.UserSettings;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class UserSettingsController {

    private final UserSettingsService settingsService;

    public UserSettingsController(UserSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserSettingsDto> getCurrentUserSettings() {
        UserSettings settings = settingsService.getCurrentUserSettings();
        return ResponseEntity.ok(UserSettingsDto.from(settings));
    }

    @PutMapping("/me")
    public ResponseEntity<UserSettingsDto> updateAllSettings(@RequestBody UpdateAllSettingsRequest request) {
        UserSettings settings = settingsService.updateAllSettings(
                request.bioPublic(),
                request.statisticsPublic(),
                request.achievementsPublic(),
                request.notificationsEnabled(),
                request.gameNotifications(),
                request.achievementNotifications(),
                request.socialNotifications(),
                request.chatNotifications(),
                request.notifyGameStarted(),
                request.notifyGameEnded(),
                request.notifyYourTurn(),
                request.notifyFriendRequests(),
                request.notifyFriendAccepted()
        );
        return ResponseEntity.ok(UserSettingsDto.from(settings));
    }

    @PutMapping("/me/privacy")
    public ResponseEntity<UserSettingsDto> updatePrivacySettings(@RequestBody UpdatePrivacySettingsRequest request) {
        UserSettings settings = settingsService.updatePrivacySettings(
                request.bioPublic(),
                request.statisticsPublic(),
                request.achievementsPublic()
        );
        return ResponseEntity.ok(UserSettingsDto.from(settings));
    }

    @PutMapping("/me/notifications")
    public ResponseEntity<UserSettingsDto> updateNotificationSettings(@RequestBody UpdateNotificationSettingsRequest request) {
        UserSettings settings = settingsService.updateNotificationSettings(
                request.enabled(),
                request.gameNotifications(),
                request.achievementNotifications(),
                request.socialNotifications(),
                request.chatNotifications(),
                request.gameStarted(),
                request.gameEnded(),
                request.yourTurn(),
                request.friendRequests(),
                request.friendAccepted()
        );
        return ResponseEntity.ok(UserSettingsDto.from(settings));
    }
}
