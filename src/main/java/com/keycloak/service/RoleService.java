package com.keycloak.service;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface RoleService {
    void assignRoles(String userId,String roleName);

    void assignMultipleRoles(String userId, List<String> roleNames);

}
