package com.tubespbo.tubesin.controller;

import com.tubespbo.tubesin.model.Product;
import com.tubespbo.tubesin.model.User;
import com.tubespbo.tubesin.repository.ProductRepository;
import com.tubespbo.tubesin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    // Add method to update auction status
    private void updateAuctionStatus(Product product) {
        // Jika status adalah "Baru", jangan ubah statusnya
        if ("Baru".equals(product.getStatus())) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        
        if (product.getEndDate() != null && now.isAfter(product.getEndDate())) {
            // If auction has ended
            if (product.getCurrentPrice() != null && product.getCurrentPrice() > product.getBasePrice()) {
                // If there were bids, mark as sold
                product.setStatus("Sold");
            } else {
                // If no bids, mark as not active
                product.setStatus("Not Active");
            }
        } else if (product.getStartDate() != null && now.isBefore(product.getStartDate())) {
            // If auction hasn't started yet
            product.setStatus("Not Active");
        } else if (product.getStartDate() != null && product.getEndDate() != null && 
                  now.isAfter(product.getStartDate()) && now.isBefore(product.getEndDate())) {
            // If auction is currently running
            product.setStatus("Active");
        } else {
            // Default status
            product.setStatus("Not Active");
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            
            Optional<User> userOpt = userRepository.findByEmail(email);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                Map<String, Object> userData = new HashMap<>();
                userData.put("id", user.getId());
                userData.put("username", user.getUsername());
                userData.put("email", user.getEmail());
                userData.put("name", user.getName());
                userData.put("phone", user.getPhone());
                userData.put("address", user.getAddress());
                userData.put("bank", user.getBank());
                userData.put("accountName", user.getAccountName());
                userData.put("accountNumber", user.getAccountNumber());
                
                response.put("success", true);
                response.put("data", userData);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "User not found");
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch profile: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody User updatedUser) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            
            Optional<User> userOpt = userRepository.findByEmail(email);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                
                // Update only allowed fields
                if (updatedUser.getName() != null) {
                    user.setName(updatedUser.getName());
                }
                if (updatedUser.getEmail() != null) {
                    user.setEmail(updatedUser.getEmail());
                }
                if (updatedUser.getPhone() != null) {
                    user.setPhone(updatedUser.getPhone());
                }
                if (updatedUser.getAddress() != null) {
                    user.setAddress(updatedUser.getAddress());
                }
                if (updatedUser.getBank() != null) {
                    user.setBank(updatedUser.getBank());
                }
                if (updatedUser.getAccountName() != null) {
                    user.setAccountName(updatedUser.getAccountName());
                }
                if (updatedUser.getAccountNumber() != null) {
                    user.setAccountNumber(updatedUser.getAccountNumber());
                }
                
                User savedUser = userRepository.save(user);
                
                // Update user data in localStorage (if applicable, typically done on frontend)
                Map<String, Object> userData = new HashMap<>();
                userData.put("id", savedUser.getId());
                userData.put("username", savedUser.getUsername());
                userData.put("email", savedUser.getEmail());
                userData.put("name", savedUser.getName());
                userData.put("phone", savedUser.getPhone());
                userData.put("address", savedUser.getAddress());
                userData.put("bank", savedUser.getBank());
                userData.put("accountName", savedUser.getAccountName());
                userData.put("accountNumber", savedUser.getAccountNumber());
                
                response.put("success", true);
                response.put("message", "Profile updated successfully");
                response.put("data", userData);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "User not found");
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update profile: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/listings")
    public ResponseEntity<Map<String, Object>> getUserListings() {
        Map<String, Object> response = new HashMap<>();
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();

            Optional<User> userOpt = userRepository.findByEmail(email);

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                List<Product> userListings = productRepository.findBySellerId(user.getId());
                
                // Update status untuk setiap produk kecuali yang baru
                for (Product product : userListings) {
                    if (!"Baru".equals(product.getStatus())) {
                        updateAuctionStatus(product);
                    }
                }
                productRepository.saveAll(userListings);

                // Sort listings by start date (newest first)
                userListings.sort((p1, p2) -> {
                    if (p1.getStartDate() == null) return 1;
                    if (p2.getStartDate() == null) return -1;
                    return p2.getStartDate().compareTo(p1.getStartDate());
                });

                response.put("success", true);
                response.put("data", userListings);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "User not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch user listings: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
} 