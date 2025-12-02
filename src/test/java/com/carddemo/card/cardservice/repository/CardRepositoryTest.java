package com.carddemo.card.cardservice.repository;

import com.carddemo.card.cardservice.model.entity.Card;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class CardRepositoryTest {
    
    @Autowired
    private CardRepository cardRepository;
    
    private Card testCard;
    
    @BeforeEach
    void setUp() {
        testCard = Card.builder()
                .cardNumber("4000123456789010")
                .accountId(10000000001L)
                .customerId(1000000001L)
                .cvvCode("123")
                .embossedName("JOHN M DOE")
                .expirationDate(LocalDate.of(2025, 12, 31))
                .activeStatus("Y")
                .cardType("CREDIT")
                .issueDate(LocalDate.of(2020, 1, 15))
                .build();
    }
    
    @Test
    void save_Success() {
        Card saved = cardRepository.save(testCard);
        
        assertThat(saved).isNotNull();
        assertThat(saved.getCardNumber()).isEqualTo(testCard.getCardNumber());
        assertThat(saved.getCreatedAt()).isNotNull();
    }
    
    @Test
    void findById_Success() {
        cardRepository.save(testCard);
        
        Optional<Card> found = cardRepository.findById(testCard.getCardNumber());
        
        assertThat(found).isPresent();
        assertThat(found.get().getCardNumber()).isEqualTo(testCard.getCardNumber());
    }
    
    @Test
    void findByAccountId_Success() {
        cardRepository.save(testCard);
        
        List<Card> cards = cardRepository.findByAccountId(testCard.getAccountId());
        
        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).getAccountId()).isEqualTo(testCard.getAccountId());
    }
    
    @Test
    void findByCustomerId_Success() {
        cardRepository.save(testCard);
        
        List<Card> cards = cardRepository.findByCustomerId(testCard.getCustomerId());
        
        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).getCustomerId()).isEqualTo(testCard.getCustomerId());
    }
    
    @Test
    void findByActiveStatus_Success() {
        cardRepository.save(testCard);
        
        List<Card> cards = cardRepository.findByActiveStatus("Y");
        
        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).getActiveStatus()).isEqualTo("Y");
    }
    
    @Test
    void findActiveCards_Success() {
        cardRepository.save(testCard);
        
        List<Card> cards = cardRepository.findActiveCards();
        
        assertThat(cards).hasSize(1);
    }
    
    @Test
    void findByCardType_Success() {
        cardRepository.save(testCard);
        
        List<Card> cards = cardRepository.findByCardType("CREDIT");
        
        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).getCardType()).isEqualTo("CREDIT");
    }
    
    @Test
    void existsByAccountId_Success() {
        cardRepository.save(testCard);
        
        boolean exists = cardRepository.existsByAccountId(testCard.getAccountId());
        
        assertThat(exists).isTrue();
    }
    
    @Test
    void countByAccountId_Success() {
        cardRepository.save(testCard);
        
        long count = cardRepository.countByAccountId(testCard.getAccountId());
        
        assertThat(count).isEqualTo(1);
    }
    
    @Test
    void countByCustomerId_Success() {
        cardRepository.save(testCard);
        
        long count = cardRepository.countByCustomerId(testCard.getCustomerId());
        
        assertThat(count).isEqualTo(1);
    }
}
