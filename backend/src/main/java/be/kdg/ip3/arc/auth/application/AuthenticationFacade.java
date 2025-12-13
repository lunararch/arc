package be.kdg.ip3.arc.auth.application;

public interface AuthenticationFacade {

    String getCurrentUserId();

    String getCurrentUsername();

    String getClaimAsString(String claimName);

    boolean isAuthenticated();
}
