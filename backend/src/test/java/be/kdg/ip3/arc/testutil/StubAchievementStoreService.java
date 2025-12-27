package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.HashMap;
import java.util.Map;

public class StubAchievementStoreService {
    
    private final Map<String, Integer> balances = new HashMap<>();
    private final Map<String, CreditAward> lastAward = new HashMap<>();
    
    public record CreditAward(int amount, String description, String referenceId) {}

    public void awardCredits(ProfileId profileId, int amount, String description, String referenceId) {
        String id = profileId.id();
        balances.merge(id, amount, Integer::sum);
        lastAward.put(id, new CreditAward(amount, description, referenceId));
    }

    public int getBalance(ProfileId profileId) {
        return balances.getOrDefault(profileId.id(), 0);
    }
    
    public CreditAward getLastAward(ProfileId profileId) {
        return lastAward.get(profileId.id());
    }
    
    public void clear() {
        balances.clear();
        lastAward.clear();
    }
}
