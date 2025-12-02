package com.carddemo.card.cardservice.repository;

import com.carddemo.card.cardservice.model.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Card entity.
 * Provides data access methods for card operations.
 */
@Repository
public interface CardRepository extends JpaRepository<Card, String> {
    
    /**
     * Find cards by account ID.
     */
    List<Card> findByAccountId(Long accountId);
    
    /**
     * Find cards by customer ID.
     */
    List<Card> findByCustomerId(Long customerId);
    
    /**
     * Find cards by active status.
     */
    List<Card> findByActiveStatus(String activeStatus);
    
    /**
     * Find active cards.
     */
    @Query("SELECT c FROM Card c WHERE c.activeStatus = 'Y'")
    List<Card> findActiveCards();
    
    /**
     * Find blocked cards.
     */
    @Query("SELECT c FROM Card c WHERE c.activeStatus = 'B'")
    List<Card> findBlockedCards();
    
    /**
     * Find expired cards by status.
     */
    @Query("SELECT c FROM Card c WHERE c.activeStatus = 'E'")
    List<Card> findExpiredCardsByStatus();
    
    /**
     * Find cards expiring by date.
     */
    @Query("SELECT c FROM Card c WHERE c.expirationDate < :currentDate")
    List<Card> findExpiredCardsByDate(@Param("currentDate") LocalDate currentDate);
    
    /**
     * Find cards expiring soon (within specified days).
     */
    @Query("SELECT c FROM Card c WHERE c.expirationDate BETWEEN :startDate AND :endDate")
    List<Card> findCardsExpiringSoon(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    /**
     * Find cards by account ID and active status.
     */
    List<Card> findByAccountIdAndActiveStatus(Long accountId, String activeStatus);
    
    /**
     * Find cards by customer ID and active status.
     */
    List<Card> findByCustomerIdAndActiveStatus(Long customerId, String activeStatus);
    
    /**
     * Find cards by card type.
     */
    List<Card> findByCardType(String cardType);
    
    /**
     * Check if card exists for account.
     */
    boolean existsByAccountId(Long accountId);
    
    /**
     * Count cards by account ID.
     */
    long countByAccountId(Long accountId);
    
    /**
     * Count cards by customer ID.
     */
    long countByCustomerId(Long customerId);
    
    /**
     * Find cards issued between dates.
     */
    @Query("SELECT c FROM Card c WHERE c.issueDate BETWEEN :startDate AND :endDate")
    List<Card> findCardsIssuedBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
