package be.kdg.ipj3.platform.backend.user.profile.application.identity;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.infrastructure.identity.IdentityProviderClient;
import be.kdg.ipj3.platform.backend.user.profile.infrastructure.identity.dto.IdentityUserUpdate;
import org.springframework.stereotype.Service;

@Service
public class KeycloakSyncService implements IdentityProviderSyncService {

    private final IdentityProviderClient identityProviderClient;

    public KeycloakSyncService(IdentityProviderClient identityProviderClient) {
        this.identityProviderClient = identityProviderClient;
    }

    /**
     * Application service for syncing a domain user with an external identity provider (like Keycloak).
     */
    @Override
    public void syncUserWithIdentityProvider(User user) {
        identityProviderClient.updateUser(user.getUserId().id().toString(), IdentityUserUpdate.fromDomain(user));
    }
}