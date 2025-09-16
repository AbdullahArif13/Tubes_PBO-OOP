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
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    // Add this method to check and update auction status
    private void updateAuctionStatus(Product product) {
        LocalDateTime now = LocalDateTime.now();
        
        // Debug log
        System.out.println("Checking status for product: " + product.getName());
        System.out.println("Current time: " + now);
        System.out.println("Start date: " + product.getStartDate());
        System.out.println("End date: " + product.getEndDate());
        System.out.println("Current status: " + product.getStatus());
        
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
            // Default status if dates are not set properly
            product.setStatus("Not Active");
        }
        
        System.out.println("New status: " + product.getStatus());
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String priceRange,
            @RequestParam(required = false) String status) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Product> products = productRepository.findAll();
            // Update status for each product
            for (Product product : products) {
                updateAuctionStatus(product);
            }
            productRepository.saveAll(products);
            // Filter by status: default hanya tampilkan 'Active' jika status tidak diberikan
            if (status == null || status.isEmpty()) {
                products = products.stream()
                    .filter(product -> "Active".equals(product.getStatus()))
                    .toList();
            } else {
                products = products.stream()
                    .filter(product -> status.equals(product.getStatus()))
                    .toList();
            }
            // Apply filters if provided
            if (category != null && !category.isEmpty()) {
                products = products.stream()
                    .filter(product -> category.equals(product.getCategory()))
                    .toList();
            }
            if (priceRange != null && !priceRange.isEmpty()) {
                String[] range = priceRange.split("-");
                if (range.length == 2) {
                    double minPrice = Double.parseDouble(range[0]);
                    double maxPrice = Double.parseDouble(range[1]);
                    products = products.stream()
                        .filter(product -> {
                            double price = product.getCurrentPrice() != null ? 
                                product.getCurrentPrice() : product.getBasePrice();
                            return price >= minPrice && price <= maxPrice;
                        })
                        .toList();
                }
            }
            response.put("success", true);
            response.put("data", products);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch products: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProductById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Product> productOpt = productRepository.findById(id);
            
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                updateAuctionStatus(product);
                productRepository.save(product);
                
                response.put("success", true);
                response.put("data", product);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Product not found");
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch product: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/related")
    public ResponseEntity<Map<String, Object>> getRelatedProducts(
            @RequestParam(required = false) Long excludeId) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Product> products = productRepository.findAll();
            
            // Exclude the specified product if provided
            if (excludeId != null) {
                products = products.stream()
                    .filter(product -> !excludeId.equals(product.getId()))
                    .toList();
            }
            
            // Limit to 4 related products
            if (products.size() > 4) {
                products = products.subList(0, 4);
            }
            
            response.put("success", true);
            response.put("data", products);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch related products: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createProduct(
            @RequestParam("namaBarang") String name,
            @RequestParam("kategori") String category,
            @RequestParam("hargaAwal") Double basePrice,
            @RequestParam("kelipatanLelang") Double increment,
            @RequestParam("mulaiLelang") @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam("akhirLelang") @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(value = "deskripsi", required = false) String description,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        Map<String, Object> response = new HashMap<>();
        try {
            // Get the authenticated user's ID
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication != null ? authentication.getName() : null;
            System.out.println("DEBUG: Authentication = " + authentication);
            System.out.println("DEBUG: Email from token = " + email);
            if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(email)) {
                throw new RuntimeException("User must be logged in to create product");
            }
            User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

            Product product = new Product();
            product.setName(name);
            product.setCategory(category);
            product.setBasePrice(basePrice);
            product.setCurrentPrice(basePrice); // Initial current price is base price
            product.setStartingPrice(basePrice); // Initial starting price is base price
            product.setIncrement(increment);
            product.setStartDate(startDate);
            product.setEndDate(endDate);
            product.setDescription(description);
            product.setStatus(status != null ? status : "Baru"); // Default status
            product.setSellerId(user.getId()); // Set the seller ID

            // Handle image upload
            List<String> imageUrls = new ArrayList<>();
            if (image != null && !image.isEmpty()) {
                String uploadDir = "uploads/";
                // Create directory if not exists
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                String originalFilename = image.getOriginalFilename();
                String fileExtension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
                Path filePath = Paths.get(uploadDir + uniqueFilename);
                Files.copy(image.getInputStream(), filePath);
                imageUrls.add("/uploads/" + uniqueFilename); // Store relative path
            } else {
                // If no image provided, use default placeholder
                imageUrls.add("/placeholder.svg");
            }
            product.setImages(imageUrls);

            Product savedProduct = productRepository.save(product);

            response.put("success", true);
            response.put("message", "Barang berhasil dititipkan!");
            response.put("data", savedProduct);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Gagal mengirim data: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateProduct(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Product> productOpt = productRepository.findById(id);
            
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                
                // Update fields if they exist in the request
                if (updates.containsKey("namaBarang")) {
                    product.setName((String) updates.get("namaBarang"));
                }
                if (updates.containsKey("kategori")) {
                    product.setCategory((String) updates.get("kategori"));
                }
                if (updates.containsKey("hargaAwal")) {
                    Double basePrice = Double.parseDouble(updates.get("hargaAwal").toString());
                    product.setBasePrice(basePrice);
                }
                if (updates.containsKey("kelipatanLelang")) {
                    Double increment = Double.parseDouble(updates.get("kelipatanLelang").toString());
                    product.setIncrement(increment);
                }
                if (updates.containsKey("mulaiLelang")) {
                    String startDateStr = (String) updates.get("mulaiLelang");
                    LocalDateTime startDate;
                    try {
                        startDate = LocalDateTime.parse(startDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
                    } catch (Exception e) {
                        startDate = LocalDateTime.parse(startDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
                    }
                    product.setStartDate(startDate);
                }
                if (updates.containsKey("akhirLelang")) {
                    String endDateStr = (String) updates.get("akhirLelang");
                    LocalDateTime endDate;
                    try {
                        endDate = LocalDateTime.parse(endDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
                    } catch (Exception e) {
                        endDate = LocalDateTime.parse(endDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
                    }
                    product.setEndDate(endDate);
                }
                if (updates.containsKey("deskripsi")) {
                    product.setDescription((String) updates.get("deskripsi"));
                }
                if (updates.containsKey("status")) {
                    product.setStatus((String) updates.get("status"));
                }
                
                // Update status based on new dates
                updateAuctionStatus(product);
                
                Product updatedProduct = productRepository.save(product);
                
                response.put("success", true);
                response.put("message", "Product updated successfully");
                response.put("data", updatedProduct);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Product not found");
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update product: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getProductsByStatus(@PathVariable String status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Product> products = productRepository.findAll();
            
            // Update status for each product
            for (Product product : products) {
                updateAuctionStatus(product);
            }
            productRepository.saveAll(products);
            
            // Filter by status
            products = products.stream()
                .filter(product -> status.equals(product.getStatus()))
                .toList();
            
            response.put("success", true);
            response.put("data", products);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to fetch products: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}/update-status")
    public ResponseEntity<Map<String, Object>> forceUpdateStatus(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Product> productOpt = productRepository.findById(id);
            
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                updateAuctionStatus(product);
                Product updatedProduct = productRepository.save(product);
                
                response.put("success", true);
                response.put("message", "Product status updated successfully");
                response.put("data", updatedProduct);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Product not found");
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update product status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
} 