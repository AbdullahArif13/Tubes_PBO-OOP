package com.tubespbo.tubesin.service;

import com.tubespbo.tubesin.model.Product;
import com.tubespbo.tubesin.model.Bid;
import com.tubespbo.tubesin.model.Transaction;
import com.tubespbo.tubesin.repository.ProductRepository;
import com.tubespbo.tubesin.repository.BidRepository;
import com.tubespbo.tubesin.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AuctionScheduler {
    private static final Logger logger = LoggerFactory.getLogger(AuctionScheduler.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private NotificationService notificationService;

    @Scheduled(fixedRate = 60000) // Run every minute
    public void checkEndedAuctions() {
        LocalDateTime now = LocalDateTime.now();
        List<Product> endedProducts = productRepository.findByEndDateBeforeAndStatusEquals(now, "Active");
        logger.info("Scheduler running at {}. Found {} ended products.", now, endedProducts.size());
        for (Product product : endedProducts) {
            logger.info("Processing product: {} (ID: {})", product.getName(), product.getId());
            Optional<Bid> highestBid = bidRepository.findTopByProductIdOrderByAmountDesc(product.getId());
            if (highestBid.isPresent()) {
                logger.info("Highest bid found: {} by user {}", highestBid.get().getAmount(), highestBid.get().getUserId());
                Transaction transaction = new Transaction();
                transaction.setProductId(product.getId());
                transaction.setBuyerId(highestBid.get().getUserId());
                transaction.setSellerId(product.getSellerId());
                transaction.setAmount(highestBid.get().getAmount());
                transaction.setStatus("Pending");
                transaction.setCreatedAt(LocalDateTime.now());
                transactionRepository.save(transaction);
                logger.info("Transaction created for product {}", product.getId());
                notificationService.createNotification(
                    "Barang Terjual",
                    "Barang Anda berhasil terlelang!",
                    "System",
                    product.getSellerId(),
                    product.getId()
                );
                notificationService.notifyAuctionEnded(product.getId(), highestBid.get().getUserId());
                notificationService.notifyLosers(product.getId(), highestBid.get().getUserId());
                logger.info("Notifications sent to seller, winner, and losers.");
            } else {
                logger.info("No bids found for product {}. Notifying seller.", product.getId());
                notificationService.notifySellerNoWinner(product.getId(), product.getSellerId());
            }
            product.setStatus("Ended");
            productRepository.save(product);
            logger.info("Product status updated to Ended for product {}", product.getId());
        }
    }
} 