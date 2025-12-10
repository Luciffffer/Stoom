package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.infrastructure.keycloak.KeycloakClient;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

@Service
public class KeycloakSyncService {

    private final KeycloakClient keycloakClient;

    public KeycloakSyncService(KeycloakClient keycloakClient) {
        this.keycloakClient = keycloakClient;
    }

    public void syncUser(User user) {
        if (user.getUserId() == null) {
            throw new RuntimeException("User does not have a Keycloak ID");
        }

        UserRepresentation updateUser = new UserRepresentation();

        updateUser.setUsername(user.getUsername());
        updateUser.setEmail(user.getEmail().email());
        updateUser.setFirstName(user.getFirstName());
        updateUser.setLastName(user.getLastName());
        updateUser.setEnabled(true);

        keycloakClient.updateUserById(user.getUserId().id().toString(), updateUser);
    }
}
