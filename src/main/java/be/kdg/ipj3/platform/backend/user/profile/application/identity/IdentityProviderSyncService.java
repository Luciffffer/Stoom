package be.kdg.ipj3.platform.backend.user.profile.application.identity;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;

public interface IdentityProviderSyncService {
    void syncUserWithIdentityProvider(User user);
}