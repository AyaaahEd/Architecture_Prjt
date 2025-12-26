package com.food.auth_service.controller;

import com.food.auth_service.entities.UserCredential;
import com.food.auth_service.service.JwtService;
import com.food.auth_service.repository.UserCredentialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserCredentialRepository repository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;

    /**
     * POST /auth/register - Inscription d'un utilisateur
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> addNewUser(@RequestBody UserCredential user) {
        // Verifier si l'email existe deja
        if (repository.findByEmail(user.getEmail()).isPresent()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Cet email est deja utilise");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        UserCredential saved = repository.save(user);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Utilisateur cree avec succes");
        response.put("userId", saved.getId());
        response.put("role", saved.getRole().name());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /auth/token - Obtention d'un token JWT
     */
    @PostMapping("/token")
    public ResponseEntity<Map<String, Object>> getToken(@RequestBody UserCredential authRequest) {
        try {
            Authentication authenticate = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getName(), authRequest.getPassword()));

            if (authenticate.isAuthenticated()) {
                // Recuperer l'utilisateur pour obtenir son role
                Optional<UserCredential> userOpt = repository.findByName(authRequest.getName());
                String role = userOpt.map(u -> u.getRole().name()).orElse("CLIENT");

                String token = jwtService.generateToken(authRequest.getName(), role);

                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("token", token);
                response.put("username", authRequest.getName());
                response.put("role", role);

                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Identifiants invalides");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("message", "Acces refuse");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * GET /auth/validate - Validation d'un token JWT
     */
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestParam String token) {
        Map<String, Object> response = new HashMap<>();

        if (jwtService.validateToken(token)) {
            String username = jwtService.extractUsername(token);
            String role = jwtService.extractRole(token);

            response.put("valid", true);
            response.put("username", username);
            response.put("role", role);

            return ResponseEntity.ok(response);
        } else {
            response.put("valid", false);
            response.put("message", "Token invalide ou expire");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    /**
     * GET /auth/user/{username} - Recuperer les infos d'un utilisateur
     */
    @GetMapping("/user/{username}")
    public ResponseEntity<Map<String, Object>> getUserInfo(@PathVariable String username) {
        Optional<UserCredential> userOpt = repository.findByName(username);

        if (userOpt.isPresent()) {
            UserCredential user = userOpt.get();
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("name", user.getName());
            response.put("email", user.getEmail());
            response.put("role", user.getRole().name());
            response.put("phone", user.getPhone());
            response.put("address", user.getAddress());

            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Utilisateur non trouve");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
}
