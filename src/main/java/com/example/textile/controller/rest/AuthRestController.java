package com.example.textile.controller.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Utilise par le front Angular pour verifier les identifiants (HTTP Basic)
// et connaitre les roles de l'utilisateur connecte.
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    public record CurrentUserResponse(String username, List<String> roles) {}

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> me(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                // Spring Security 7 ajoute aussi des autorites de facteur (FACTOR_PASSWORD...) : on ne garde que les roles
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .toList();
        return ResponseEntity.ok(new CurrentUserResponse(authentication.getName(), roles));
    }
}
