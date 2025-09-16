package com.tubespbo.tubesin.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tubespbo.tubesin.model.Bid;
import com.tubespbo.tubesin.model.Product;
import com.tubespbo.tubesin.model.User;
import com.tubespbo.tubesin.repository.BidRepository;
import com.tubespbo.tubesin.repository.ProductRepository;
import com.tubespbo.tubesin.repository.UserRepository;

@Service
public class BidService {

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private NotificationService notificationService;

    public boolean isValidBid(Double newBidAmount, Product product) {
        List<Bid> bids = bidRepository.findByProductId(product.getId());
        if (bids.isEmpty()) return true;
        double minIncrement = 1000.0;
        return newBidAmount > bids.get(0).getAmount() + minIncrement;
    }

    public Bid placeBid(Long productId, Long userId, Double amount) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate bid amount
        if (amount <= product.getCurrentPrice()) {
            throw new RuntimeException("Bid amount must be higher than current price");
        }

        // Create and save bid
        Bid bid = new Bid();
        bid.setAmount(amount);
        bid.setBidDate(LocalDateTime.now());
        bid.setUser(user);
        bid.setProduct(product);
        bid = bidRepository.save(bid);

        // Update product current price
        product.setCurrentPrice(amount);
        productRepository.save(product);

        // Notify seller
        notificationService.notifyNewBid(productId, userId, amount);

        return bid;
    }

    public List<Bid> getProductBids(Long productId) {
        return bidRepository.findByProductIdOrderByAmountDesc(productId);
    }

    public List<Bid> getUserBids(Long userId) {
        return bidRepository.findByUserId(userId);
    }

    public Bid getHighestBid(Long productId) {
        return bidRepository.findTopByProductIdOrderByAmountDesc(productId)
            .orElseThrow(() -> new RuntimeException("No bids found for this product"));
    }

    public Bid createBid(Long productId, Long userId, Double amount) {
        Bid bid = new Bid();
        bid.setUserId(userId);
        bid.setAmount(amount);
        bid.setBidDate(java.time.LocalDateTime.now());
        return bidRepository.save(bid);
    }

    public List<Bid> getAllBids() {
        return bidRepository.findAll();
    }
}
