package be.kdg.ip3.arc.profile.exceptions;

public class ProfileNotFoundException extends RuntimeException {
    public ProfileNotFoundException(String message) {
        super(message);
    }
    
    public ProfileNotFoundException(String profileId, Throwable cause) {
        super("Profile with ID " + profileId + " not found", cause);
    }
}
