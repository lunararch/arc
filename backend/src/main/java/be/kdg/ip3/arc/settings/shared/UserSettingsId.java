package be.kdg.ip3.arc.settings.shared;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record UserSettingsId(String id) {

    public UserSettingsId {
        Assert.notNull(id, "UserSettingsId cannot be null");
    }

    public static UserSettingsId of(String value) {
        return new UserSettingsId(value);
    }

    public static UserSettingsId generate() {
        return new UserSettingsId("settings-" + UUID.randomUUID());
    }
}
