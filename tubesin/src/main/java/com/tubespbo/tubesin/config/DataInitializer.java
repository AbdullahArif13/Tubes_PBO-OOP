package com.tubespbo.tubesin.config;

import com.tubespbo.tubesin.model.User;
import com.tubespbo.tubesin.model.Product;
import com.tubespbo.tubesin.model.Notification;
import com.tubespbo.tubesin.repository.UserRepository;
import com.tubespbo.tubesin.repository.ProductRepository;
import com.tubespbo.tubesin.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create admin user if not exists
        if (!userRepository.findByEmail("admin@example.com").isPresent()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setName("Administrator");
            admin.setEmail("admin@example.com");
            admin.setPhone("08123456789");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setAddress("Admin Address");
            admin.setBank("BCA");
            admin.setAccountName("Admin Account");
            admin.setAccountNumber("1234567890");
            userRepository.save(admin);
        }

        // Create test user if not exists
        if (!userRepository.findByEmail("user@example.com").isPresent()) {
            User user = new User();
            user.setUsername("user");
            user.setName("Test User");
            user.setEmail("user@example.com");
            user.setPhone("08987654321");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setAddress("User Address");
            user.setBank("Mandiri");
            user.setAccountName("User Account");
            user.setAccountNumber("0987654321");
            userRepository.save(user);
        }

        // Create test notifications
        User admin = userRepository.findByEmail("admin@example.com").get();
        User user = userRepository.findByEmail("user@example.com").get();

        // Notification 1
        Notification notification1 = new Notification();
        notification1.setTitle("Welcome");
        notification1.setMessage("Welcome to our auction platform!");
        notification1.setType("System");
        notification1.setUserId(admin.getId());
        notification1.setIsRead(true);
        notification1.setCreatedAt(LocalDateTime.now());
        notification1.setReadAt(LocalDateTime.now());
        notificationRepository.save(notification1);

        // Notification 2
        Notification notification2 = new Notification();
        notification2.setTitle("New Bid");
        notification2.setMessage("You have received a new bid!");
        notification2.setType("Bid");
        notification2.setUserId(user.getId());
        notification2.setIsRead(false);
        notification2.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification2);

        // Notification 3
        Notification notification3 = new Notification();
        notification3.setTitle("Auction Ended");
        notification3.setMessage("Your auction has ended!");
        notification3.setType("System");
        notification3.setUserId(admin.getId());
        notification3.setIsRead(false);
        notification3.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification3);
    }
} 