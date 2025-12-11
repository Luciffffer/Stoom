package be.kdg.ipj3.platform.backend.user.profile.infrastructure.identity;

import be.kdg.ipj3.platform.backend.user.profile.infrastructure.identity.dto.IdentityUserUpdate;

public interface IdentityProviderClient {
    void updateUser(String identityProviderId, IdentityUserUpdate updates);
}
