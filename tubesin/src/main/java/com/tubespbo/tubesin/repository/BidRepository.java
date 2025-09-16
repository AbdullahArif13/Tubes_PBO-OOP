package com.tubespbo.tubesin.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tubespbo.tubesin.model.Bid;
import com.tubespbo.tubesin.model.Product;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByProductId(Long productId);
    List<Bid> findByUserId(Long userId);
    Optional<Bid> findTopByProductIdOrderByAmountDesc(Long productId);
    List<Bid> findByProductIdOrderByAmountDesc(Long productId);
}
