package com.tubespbo.tubesin.controller;

import com.tubespbo.tubesin.config.JwtUtils;
import com.tubespbo.tubesin.dto.LoginRequest;
import com.tubespbo.tubesin.model.User;
import com.tubespbo.tubesin.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Validate required fields
            if (user.getName() == null || user.getName().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Nama tidak boleh kosong");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Username tidak boleh kosong");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Email tidak boleh kosong");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Nomor telepon tidak boleh kosong");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Password tidak boleh kosong");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            User registeredUser = authService.registerUser(user);
            response.put("success", true);
            response.put("message", "User registered successfully");
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", registeredUser.getId());
            userData.put("username", registeredUser.getUsername());
            userData.put("email", registeredUser.getEmail());
            userData.put("name", registeredUser.getName());
            userData.put("phone", registeredUser.getPhone());
            response.put("data", userData);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> authenticateUser(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Generate JWT token
            String jwt = jwtUtils.generateToken(loginRequest.getEmail());

            // Get user details
            User user = authService.findByEmail(loginRequest.getEmail());

            response.put("success", true);
            response.put("message", "User logged in successfully");
            response.put("token", jwt);
            
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("email", user.getEmail());
            userData.put("name", user.getName());
            userData.put("phone", user.getPhone());
            response.put("data", userData);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Invalid credentials: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }
    }
} 