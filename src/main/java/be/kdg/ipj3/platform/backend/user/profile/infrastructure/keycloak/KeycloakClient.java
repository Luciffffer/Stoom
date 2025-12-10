package be.kdg.ipj3.platform.backend.user.profile.infrastructure.keycloak;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class KeycloakClient {
    private final Keycloak keycloak;
    private final String realm;

    public KeycloakClient(Keycloak keycloak, String realm) {
        this.keycloak = keycloak;
        this.realm = realm;
    }


    public void updateUserById(String keycloakId, UserRepresentation updates) {
        RealmResource realmResource = keycloak.realm(realm);
        UsersResource usersResource = realmResource.users();
        UserResource userResource = usersResource.get(keycloakId);

        UserRepresentation existingUser = userResource.toRepresentation();



        existingUser.setUsername(updates.getUsername());
        existingUser.setEmail(updates.getEmail());
        existingUser.setFirstName(updates.getFirstName());
        existingUser.setLastName(updates.getLastName());
        existingUser.setEnabled(updates.isEnabled());

        try {
            userResource.update(existingUser);
        } catch (jakarta.ws.rs.BadRequestException e) {
            // Extract the actual error message from Keycloak
            String responseBody = e.getResponse().readEntity(String.class);
            throw new RuntimeException("Keycloak update failed: " + responseBody, e);
        }
    }
}
