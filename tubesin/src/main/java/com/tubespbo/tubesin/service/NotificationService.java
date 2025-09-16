package com.tubespbo.tubesin.service;

import com.tubespbo.tubesin.model.Notification;
import com.tubespbo.tubesin.model.User;
import com.tubespbo.tubesin.model.Product;
import com.tubespbo.tubesin.model.Bid;
import com.tubespbo.tubesin.repository.NotificationRepository;
import com.tubespbo.tubesin.repository.UserRepository;
import com.tubespbo.tubesin.repository.ProductRepository;
import com.tubespbo.tubesin.repository.BidRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BidRepository bidRepository;

    public Notification createNotification(String title, String message, String type, Long userId, Long relatedId) {
        Notification notification = new Notification(title, message, type, userId);
        notification.setRelatedId(relatedId);
        return notificationRepository.save(notification);
    }

    public void notifyNewBid(Long productId, Long bidderId, Double amount) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        
        User seller = userRepository.findById(product.getSellerId())
            .orElseThrow(() -> new RuntimeException("Seller not found"));

        String title = "Bid Baru";
        String message = String.format("Anda menerima bid baru sebesar Rp %,.2f", amount);
        createNotification(title, message, "Bid", seller.getId(), productId);
    }

    public void notifyAuctionEnded(Long productId, Long winnerId) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        
        User seller = userRepository.findById(product.getSellerId())
            .orElseThrow(() -> new RuntimeException("Seller not found"));

        // Notify seller
        String title = "Lelang Selesai";
        String message = "Lelang Anda telah berakhir dan ada pemenang";
        createNotification(title, message, "System", seller.getId(), productId);

        // Notify winner
        if (winnerId != null) {
            String winnerTitle = "Selamat! Anda Menang";
            String winnerMessage = "Anda memenangkan lelang ini. Silakan lakukan pembayaran.";
            createNotification(winnerTitle, winnerMessage, "System", winnerId, productId);
        }
    }

    public void notifyPaymentReceived(Long transactionId, Long sellerId) {
        String title = "Pembayaran Diterima";
        String message = "Pembayaran untuk transaksi telah diterima";
        createNotification(title, message, "Transaction", sellerId, transactionId);
    }

    public void notifyPaymentUploaded(Long transactionId, Long buyerId) {
        String title = "Bukti Pembayaran Diunggah";
        String message = "Pembeli telah mengunggah bukti pembayaran";
        createNotification(title, message, "Transaction", buyerId, transactionId);
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }

    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
        });
    }

    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications = getUnreadNotifications(userId);
        unreadNotifications.forEach(notification -> {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        });
        notificationRepository.saveAll(unreadNotifications);
    }

    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    public void deleteAllNotifications(Long userId) {
        notificationRepository.deleteByUserId(userId);
    }

    public void notifyLosers(Long productId, Long winnerId) {
        List<Bid> bids = productRepository.findById(productId)
            .map(product -> bidRepository.findByProductId(productId))
            .orElse(java.util.Collections.emptyList());
        List<Long> bidderIds = bids.stream()
            .map(Bid::getUserId)
            .distinct()
            .filter(userId -> !userId.equals(winnerId))
            .toList();
        for (Long userId : bidderIds) {
            String title = "Lelang Selesai";
            String message = "Maaf, Anda tidak memenangkan lelang untuk produk ini.";
            createNotification(title, message, "System", userId, productId);
        }
    }

    public void notifySellerNoWinner(Long productId, Long sellerId) {
        String title = "Lelang Selesai - Tidak Ada Pemenang";
        String message = "Lelang untuk barang Anda berakhir tanpa pemenang.";
        createNotification(title, message, "System", sellerId, productId);
    }
} 