package com.keycloak.controller;


import com.keycloak.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @PostMapping("/assign")
    public ResponseEntity<?> assignRoles(@RequestParam String userId, @RequestParam String roleName){
        roleService.assignRoles(userId, roleName);
        return ResponseEntity.status(HttpStatus.CREATED).build();

    }


    @PostMapping("/assigns")
    public ResponseEntity<?> assignMultipleRoles(@RequestParam String userId, @RequestParam List<String> roleNames){
        roleService.assignMultipleRoles(userId, roleNames);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @PreAuthorize("hasRole('USER')")
    @GetMapping("/role-based")
    public ResponseEntity<?> testForMergeRole() {
        return ResponseEntity.ok("I HAVE ACCESS with USER role");
    }



}

