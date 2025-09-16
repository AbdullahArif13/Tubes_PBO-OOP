package com.tubespbo.tubesin.controller;

import com.tubespbo.tubesin.model.Product;
import com.tubespbo.tubesin.model.Transaction;
import com.tubespbo.tubesin.model.User;
import com.tubespbo.tubesin.repository.ProductRepository;
import com.tubespbo.tubesin.repository.TransactionRepository;
import com.tubespbo.tubesin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllTransactions() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Transaction> transactions = transactionRepository.findAll();
            response.put("success", true);
            response.put("data", transactions);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch transactions: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> getUserTransactions() {
        Map<String, Object> response = new HashMap<>();
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();

            User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

            // Get transactions where user is either buyer or seller
            List<Transaction> transactions = transactionRepository.findByBuyerIdOrSellerId(user.getId(), user.getId());

            // Sort transactions by creation date (newest first)
            transactions.sort((t1, t2) -> t2.getCreatedAt().compareTo(t1.getCreatedAt()));

            response.put("success", true);
            response.put("data", transactions);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch transactions: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTransactionById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

            response.put("success", true);
            response.put("data", transaction);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch transaction: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createTransaction(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long productId = Long.parseLong(request.get("productId").toString());
            Long buyerId = Long.parseLong(request.get("buyerId").toString());
            Double amount = Double.parseDouble(request.get("amount").toString());

            Optional<Product> productOpt = productRepository.findById(productId);
            Optional<User> buyerOpt = userRepository.findById(buyerId);

            if (productOpt.isEmpty() || buyerOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Product or buyer not found");
                return ResponseEntity.badRequest().body(response);
            }

            Product product = productOpt.get();
            User buyer = buyerOpt.get();

            // Create transaction
            Transaction transaction = new Transaction();
            transaction.setProduct(product);
            transaction.setBuyer(buyer);
            transaction.setSeller(userRepository.findById(product.getSellerId()).orElse(null));
            transaction.setAmount(amount);
            transaction.setStatus("Pending");
            transaction.setCreatedAt(LocalDateTime.now());

            Transaction savedTransaction = transactionRepository.save(transaction);

            response.put("success", true);
            response.put("message", "Transaction created successfully");
            response.put("data", savedTransaction);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create transaction: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{id}/upload-payment")
    public ResponseEntity<Map<String, Object>> uploadPaymentProof(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

            // Here you would typically handle file upload to storage
            // For now, we'll just update the status
            transaction.setStatus("Paid");
            transaction.setPaymentProof("payment_proof_url"); // Replace with actual URL after file upload
            transactionRepository.save(transaction);

            response.put("success", true);
            response.put("message", "Payment proof uploaded successfully");
            response.put("data", transaction);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to upload payment proof: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateTransactionStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        Map<String, Object> response = new HashMap<>();
        try {
            Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

            String newStatus = statusUpdate.get("status");
            if (newStatus == null) {
                throw new RuntimeException("Status is required");
            }

            transaction.setStatus(newStatus);
            transactionRepository.save(transaction);

            response.put("success", true);
            response.put("message", "Transaction status updated successfully");
            response.put("data", transaction);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update transaction status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
} 