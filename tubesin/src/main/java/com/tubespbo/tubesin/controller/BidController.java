package com.tubespbo.tubesin.controller;

import com.tubespbo.tubesin.model.Bid;
import com.tubespbo.tubesin.model.User;
import com.tubespbo.tubesin.service.BidService;
import com.tubespbo.tubesin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bids")
@CrossOrigin(origins = "*")
public class BidController {

    @Autowired
    private BidService bidService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/{productId}")
    public ResponseEntity<Map<String, Object>> placeBid(
            @PathVariable Long productId,
            @RequestBody Map<String, Double> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();

            User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

            Double amount = request.get("amount");
            if (amount == null) {
                throw new RuntimeException("Bid amount is required");
            }

            Bid bid = bidService.placeBid(productId, user.getId(), amount);
            response.put("success", true);
            response.put("data", bid);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to place bid: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<Map<String, Object>> getProductBids(@PathVariable Long productId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Bid> bids = bidService.getProductBids(productId);
            response.put("success", true);
            response.put("data", bids);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch bids: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> getUserBids() {
        Map<String, Object> response = new HashMap<>();
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();

            User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

            List<Bid> bids = bidService.getUserBids(user.getId());
            response.put("success", true);
            response.put("data", bids);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch user bids: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/product/{productId}/highest")
    public ResponseEntity<Map<String, Object>> getHighestBid(@PathVariable Long productId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Bid highestBid = bidService.getHighestBid(productId);
            response.put("success", true);
            response.put("data", highestBid);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch highest bid: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllBids() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Bid> bids = bidService.getAllBids();
            response.put("success", true);
            response.put("data", bids);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch all bids: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createBid(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long productId = Long.parseLong(request.get("productId").toString());
            Double amount = Double.parseDouble(request.get("amount").toString());
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
            Bid bid = bidService.placeBid(productId, user.getId(), amount);
            response.put("success", true);
            response.put("data", bid);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create bid: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
