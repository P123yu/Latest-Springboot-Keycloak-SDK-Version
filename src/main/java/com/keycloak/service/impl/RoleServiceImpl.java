package com.keycloak.service.impl;

import com.keycloak.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final Keycloak keycloak;

    @Value("${keycloak.realm}")
    public String realm;

    @Override
    public void assignRoles(String userId, String roleName) {

        System.out.println(userId+" "+roleName+"^^^^^^^^^^^^^^^^^^88^^^^^^^^^^^^^^^^^^^^^^^^^^^^^");
        // get user by userid

        // [user_resource <== user id]==> special user resource
        UsersResource usersResource=keycloak.realm(realm).users();
        UserResource userResource=usersResource.get(userId);

        // get roles
        RolesResource rolesResource=keycloak.realm(realm).roles();
        RoleRepresentation roleRepresentation=rolesResource.get(roleName).toRepresentation();

        // add roles to user
        userResource.roles().realmLevel().add(List.of(roleRepresentation));

    }


    @Override
    public void assignMultipleRoles(String userId, List<String> roleNames) {
        System.out.println(userId + " " + roleNames + " ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^");

        // get user by userid
        UsersResource usersResource = keycloak.realm(realm).users();
        UserResource userResource = usersResource.get(userId);

        // collect all role representations
        List<RoleRepresentation> roleRepresentations = roleNames.stream()
                .map(roleName -> keycloak.realm(realm).roles().get(roleName).toRepresentation())
                .toList();

        // assign all roles at once
        userResource.roles().realmLevel().add(roleRepresentations);
    }

}
