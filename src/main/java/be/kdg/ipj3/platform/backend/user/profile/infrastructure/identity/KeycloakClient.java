package be.kdg.ipj3.platform.backend.user.profile.infrastructure.identity;

import be.kdg.ipj3.platform.backend.common.infrastructure.exception.IdentityProviderException;
import be.kdg.ipj3.platform.backend.user.profile.infrastructure.identity.dto.IdentityUserUpdate;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Component;


@Component
public class KeycloakClient implements IdentityProviderClient {
    private final Keycloak keycloak;
    private final String realm;

    public KeycloakClient(Keycloak keycloak, String realm) {
        this.keycloak = keycloak;
        this.realm = realm;
    }

    @Override
    public void updateUser(String identityProviderId, IdentityUserUpdate updates) {

        RealmResource realmResource = keycloak.realm(realm);
        UsersResource usersResource = realmResource.users();
        UserResource userResource = usersResource.get(identityProviderId);

        UserRepresentation existingUser = userResource.toRepresentation();

        existingUser.setUsername(updates.username());
        existingUser.setEmail(updates.email());
        existingUser.setFirstName(updates.firstName());
        existingUser.setLastName(updates.lastName());

        try {
            userResource.update(existingUser);
        } catch (jakarta.ws.rs.BadRequestException e) {
            String responseBody = e.getResponse().readEntity(String.class);
            throw new IdentityProviderException("Invalid user data: " + responseBody, e);
        } catch (Exception e) {
            throw new IdentityProviderException("Failed to update user in Keycloak", e);
        }
    }
}
