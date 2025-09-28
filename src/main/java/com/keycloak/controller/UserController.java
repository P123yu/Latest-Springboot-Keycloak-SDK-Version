package com.keycloak.controller;

import com.keycloak.entity.User;
import com.keycloak.service.UserService;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin("*")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> createUser(@RequestBody User user){
        Response response= userService.createUser(user);
        if(response.getStatus()==201){
            return ResponseEntity.status(HttpStatus.CREATED.value()).build();
        }
        else{
            return ResponseEntity.badRequest().build();
        }
    }


    @PostMapping("/send-verification-email/{userId}")
    public ResponseEntity<?>sendVerificationEmail(@PathVariable String userId){
        userService.sendVerificationEmail(userId);
        return ResponseEntity.status(201).build();
    }



    @PutMapping("/forgotPassword/{username}")
    public ResponseEntity<?>forgotPassword(@PathVariable String username){
        userService.forgotPassword(username);
        return ResponseEntity.status(204).build();  // no content
    }



}
