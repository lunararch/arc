package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.achievementstore.shared.WalletId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.Optional;

public interface ProfileWalletRepository {

    ProfileWallet save(ProfileWallet wallet);

    Optional<ProfileWallet> findById(WalletId id);

    Optional<ProfileWallet> findByProfileId(ProfileId profileId);

    void delete(WalletId id);
}
