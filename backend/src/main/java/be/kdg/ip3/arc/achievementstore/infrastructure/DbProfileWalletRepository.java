package be.kdg.ip3.arc.achievementstore.infrastructure;

import be.kdg.ip3.arc.achievementstore.domain.ProfileWallet;
import be.kdg.ip3.arc.achievementstore.domain.ProfileWalletRepository;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaProfileWalletEntity;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaProfileWalletRepository;
import be.kdg.ip3.arc.achievementstore.shared.WalletId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbProfileWalletRepository implements ProfileWalletRepository {

    private final JpaProfileWalletRepository jpaRepository;

    public DbProfileWalletRepository(JpaProfileWalletRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ProfileWallet save(ProfileWallet wallet) {
        JpaProfileWalletEntity entity = JpaProfileWalletEntity.fromDomain(wallet);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<ProfileWallet> findById(WalletId id) {
        return jpaRepository.findById(id.id()).map(JpaProfileWalletEntity::toDomain);
    }

    @Override
    public Optional<ProfileWallet> findByProfileId(ProfileId profileId) {
        return jpaRepository.findByProfileId(profileId.id()).map(JpaProfileWalletEntity::toDomain);
    }

    @Override
    public void delete(WalletId id) {
        jpaRepository.deleteById(id.id());
    }
}
