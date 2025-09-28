package com.keycloak.service.impl;

import com.keycloak.entity.User;
import com.keycloak.service.UserService;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final Keycloak keycloak;

    @Value("${keycloak.realm}")
    public String realm;


//    @Override
//    public Response createUser(User user) {
//
//        // for user
//        UserRepresentation userRepresentation= new UserRepresentation();
//        userRepresentation.setEnabled(true);
//        userRepresentation.setUsername(user.getUsername());
//        userRepresentation.setEmail(user.getUsername()); // consider username as email
//        userRepresentation.setFirstName(user.getFirstName());
//        userRepresentation.setLastName(user.getLastName());
//        userRepresentation.setEmailVerified(false);
//
//
//        // for credentials
//        CredentialRepresentation credentialRepresentation=new CredentialRepresentation();
//        credentialRepresentation.setValue(user.getPassword());
//        credentialRepresentation.setType(CredentialRepresentation.PASSWORD);
//
//        // set password in user
//        userRepresentation.setCredentials(List.of(credentialRepresentation));
//
//        // set this user to keycloak
//
//        UsersResource usersResource=keycloak.realm(realm).users();
//
//        return usersResource.create(userRepresentation);
//    }
//}



    @Override
    public Response createUser(User user) {
        // 1. Build UserRepresentation
        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setEnabled(true);
        userRepresentation.setUsername(user.getUsername());
        userRepresentation.setEmail(user.getUsername());
        userRepresentation.setFirstName(user.getFirstName());
        userRepresentation.setLastName(user.getLastName());
        userRepresentation.setEmailVerified(false);

        CredentialRepresentation credentialRepresentation = new CredentialRepresentation();
        credentialRepresentation.setValue(user.getPassword());
        credentialRepresentation.setType(CredentialRepresentation.PASSWORD);
        userRepresentation.setCredentials(List.of(credentialRepresentation));

        // 2. Create user
        UsersResource usersResource = keycloak.realm(realm).users();
        Response response = usersResource.create(userRepresentation);

        if (response.getStatus() == 201) {
            // 3. Get userId
            String userId = CreatedResponseUtil.getCreatedId(response);

            // 4. Get the role
            RoleRepresentation userRole = keycloak.realm(realm).roles()
                    .get("USER") // must exist in Realm Roles
                    .toRepresentation();

            // 5. Assign role to the user
            usersResource.get(userId)
                    .roles()
                    .realmLevel()
                    .add(Collections.singletonList(userRole));
        }

        return response;
    }



    // send email
    @Override
    public void sendVerificationEmail(String userId) {
        UsersResource usersResource=keycloak.realm(realm).users();
        usersResource.get(userId).sendVerifyEmail();
    }



//    @Override
//    public void forgotPassword(String username) {
//        UsersResource usersResource = keycloak.realm(realm).users();
//        List<UserRepresentation> userRepresentations = usersResource.searchByUsername(username, true);
//        UserRepresentation userRepresentation1 = userRepresentations.get(0);
//        // convert user representation back to user resource
//        UserResource userResource = usersResource.get(userRepresentation1.getId());
//        userResource.executeActionsEmail(List.of("UPDATE_PASSWORD"));
//    }



    @Override
    public void forgotPassword(String username) {
        UsersResource usersResource = keycloak.realm(realm).users();
        List<UserRepresentation> userRepresentations = usersResource.searchByUsername(username, true);

        if (userRepresentations.isEmpty()) {
            throw new IllegalArgumentException("User not found: " + username);
        }

        UserRepresentation userRepresentation = userRepresentations.get(0);
        UserResource userResource = usersResource.get(userRepresentation.getId());
        userResource.executeActionsEmail(List.of("UPDATE_PASSWORD"));
    }



}

