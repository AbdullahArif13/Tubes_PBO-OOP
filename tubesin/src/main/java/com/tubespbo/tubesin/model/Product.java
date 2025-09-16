package com.tubespbo.tubesin.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "products")
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "nickname")
    private String nickname;

    @Column(name = "base_price", nullable = false)
    private Double basePrice;

    @Column(name = "current_price")
    private Double currentPrice;

    @Column(name = "starting_price", nullable = false)
    private Double startingPrice;

    @Column
    private String category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "contact_person")
    private String contactPerson;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "start_date")
    private LocalDateTime startDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column
    private Double increment;

    @Column
    private String status;

    @Column
    private Integer views;

    @Column
    private Integer shares;

    @ElementCollection
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    private List<String> images;

    @Column(name = "seller_id")
    private Long sellerId;

    // Constructors
    public Product() {}

    public Product(String name, Double startingPrice) {
        this.name = name;
        this.startingPrice = startingPrice;
    }

    // Getters and setters
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getNickname() { return nickname; }

    public void setNickname(String nickname) { this.nickname = nickname; }

    public Double getBasePrice() { return basePrice; }

    public void setBasePrice(Double basePrice) { this.basePrice = basePrice; }

    public Double getCurrentPrice() { return currentPrice; }

    public void setCurrentPrice(Double currentPrice) { this.currentPrice = currentPrice; }

    public Double getStartingPrice() { return startingPrice; }

    public void setStartingPrice(Double startingPrice) { this.startingPrice = startingPrice; }

    public String getCategory() { return category; }

    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public String getContactPerson() { return contactPerson; }

    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public LocalDateTime getStartDate() { return startDate; }

    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getEndDate() { return endDate; }

    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }

    public Double getIncrement() { return increment; }

    public void setIncrement(Double increment) { this.increment = increment; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public Integer getViews() { return views; }

    public void setViews(Integer views) { this.views = views; }

    public Integer getShares() { return shares; }

    public void setShares(Integer shares) { this.shares = shares; }

    public List<String> getImages() { return images; }

    public void setImages(List<String> images) { this.images = images; }

    public Long getSellerId() { return sellerId; }

    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
}
