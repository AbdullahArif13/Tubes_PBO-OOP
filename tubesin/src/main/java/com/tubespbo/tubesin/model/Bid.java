    package com.tubespbo.tubesin.model;

    import java.time.LocalDateTime;

    import jakarta.persistence.Column;
    import jakarta.persistence.Entity;
    import jakarta.persistence.GeneratedValue;
    import jakarta.persistence.GenerationType;
    import jakarta.persistence.Id;
    import jakarta.persistence.JoinColumn;
    import jakarta.persistence.ManyToOne;
    import jakarta.persistence.Table;
    import com.fasterxml.jackson.annotation.JsonFormat;
    
    @Entity
    @Table(name = "bids")
    public class Bid {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "user_id")
        private Long userId;

        @Column(name = "amount")
        private Double amount;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Column(name = "bid_date")
        private LocalDateTime bidDate;

        @Column(name = "product_id")
        private Long productId;

        @ManyToOne
        @JoinColumn(name = "user_id", insertable = false, updatable = false)
        private User user;

        @ManyToOne
        @JoinColumn(name = "product_id", insertable = false, updatable = false)
        private Product product;

        // Constructors
        public Bid() {}

        public Bid(Double amount, LocalDateTime bidDate, User user, Product product) {
            this.amount = amount;
            this.bidDate = bidDate;
            this.user = user;
            this.userId = user.getId();
            this.product = product;
        }

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Double getAmount() {
            return amount;
        }

        public void setAmount(Double amount) {
            this.amount = amount;
        }

        public LocalDateTime getBidDate() {
            return bidDate;
        }

        public void setBidDate(LocalDateTime bidDate) {
            this.bidDate = bidDate;
        }

        public User getUser() {
            return user;
        }

        public void setUser(User user) {
            this.user = user;
            if (user != null) {
                this.userId = user.getId();
            }
        }

        public Product getProduct() {
            return product;
        }

        public void setProduct(Product product) {
            this.product = product;
            if (product != null) {
                this.productId = product.getId();
            }
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }
    }
    