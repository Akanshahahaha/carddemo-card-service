package com.carddemo.card.cardservice.service;

import com.carddemo.card.cardservice.exception.DuplicateResourceException;
import com.carddemo.card.cardservice.exception.InvalidDataException;
import com.carddemo.card.cardservice.exception.ResourceNotFoundException;
import com.carddemo.card.cardservice.model.dto.*;
import com.carddemo.card.cardservice.model.entity.Card;
import com.carddemo.card.cardservice.repository.CardRepository;
import com.carddemo.card.cardservice.service.impl.CardServiceImpl;
import com.carddemo.card.cardservice.util.CardMapper;
import com.carddemo.card.cardservice.util.LuhnValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {
    
    @Mock
    private CardRepository cardRepository;
    
    @Mock
    private CardMapper cardMapper;
    
    @Mock
    private LuhnValidator luhnValidator;
    
    @InjectMocks
    private CardServiceImpl cardService;
    
    private Card testCard;
    private CardRequest testRequest;
    private CardResponse testResponse;
    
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
        
        testRequest = CardRequest.builder()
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
        
        testResponse = CardResponse.builder()
                .cardNumber("4000123456789010")
                .maskedCardNumber("************9010")
                .accountId(10000000001L)
                .customerId(1000000001L)
                .embossedName("JOHN M DOE")
                .expirationDate(LocalDate.of(2025, 12, 31))
                .activeStatus("Y")
                .cardType("CREDIT")
                .issueDate(LocalDate.of(2020, 1, 15))
                .isActive(true)
                .isBlocked(false)
                .isExpired(false)
                .build();
    }
    
    @Test
    void issueCard_Success() {
        when(cardRepository.existsById(testRequest.getCardNumber())).thenReturn(false);
        when(luhnValidator.validateCardNumber(testRequest.getCardNumber())).thenReturn(true);
        when(cardMapper.toEntity(testRequest)).thenReturn(testCard);
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        when(cardMapper.toResponse(testCard)).thenReturn(testResponse);
        
        CardResponse result = cardService.issueCard(testRequest);
        
        assertThat(result).isNotNull();
        assertThat(result.getCardNumber()).isEqualTo(testRequest.getCardNumber());
        verify(cardRepository).save(any(Card.class));
    }
    
    @Test
    void issueCard_DuplicateCardNumber_ThrowsException() {
        when(cardRepository.existsById(testRequest.getCardNumber())).thenReturn(true);
        
        assertThatThrownBy(() -> cardService.issueCard(testRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }
    
    @Test
    void issueCard_InvalidLuhn_ThrowsException() {
        when(cardRepository.existsById(testRequest.getCardNumber())).thenReturn(false);
        when(luhnValidator.validateCardNumber(testRequest.getCardNumber())).thenReturn(false);
        
        assertThatThrownBy(() -> cardService.issueCard(testRequest))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("Luhn algorithm");
    }
    
    @Test
    void getCardByNumber_Success() {
        when(cardRepository.findById(testCard.getCardNumber())).thenReturn(Optional.of(testCard));
        when(cardMapper.toResponse(testCard)).thenReturn(testResponse);
        
        CardResponse result = cardService.getCardByNumber(testCard.getCardNumber());
        
        assertThat(result).isNotNull();
        assertThat(result.getCardNumber()).isEqualTo(testCard.getCardNumber());
    }
    
    @Test
    void getCardByNumber_NotFound_ThrowsException() {
        when(cardRepository.findById(anyString())).thenReturn(Optional.empty());
        
        assertThatThrownBy(() -> cardService.getCardByNumber("9999999999999999"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }
    
    @Test
    void getAllCards_Success() {
        List<Card> cards = Arrays.asList(testCard);
        when(cardRepository.findAll()).thenReturn(cards);
        when(cardMapper.toResponse(any(Card.class))).thenReturn(testResponse);
        
        List<CardResponse> result = cardService.getAllCards();
        
        assertThat(result).hasSize(1);
    }
    
    @Test
    void updateCard_Success() {
        CardUpdateRequest updateRequest = CardUpdateRequest.builder()
                .embossedName("JOHN DOE JR")
                .build();
        
        when(cardRepository.findById(testCard.getCardNumber())).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        when(cardMapper.toResponse(testCard)).thenReturn(testResponse);
        
        CardResponse result = cardService.updateCard(testCard.getCardNumber(), updateRequest);
        
        assertThat(result).isNotNull();
        verify(cardMapper).updateEntity(updateRequest, testCard);
    }
    
    @Test
    void updateCardStatus_Success() {
        CardStatusUpdateRequest statusRequest = CardStatusUpdateRequest.builder()
                .activeStatus("B")
                .reason("Lost card")
                .build();
        
        when(cardRepository.findById(testCard.getCardNumber())).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        when(cardMapper.toResponse(testCard)).thenReturn(testResponse);
        
        CardResponse result = cardService.updateCardStatus(testCard.getCardNumber(), statusRequest);
        
        assertThat(result).isNotNull();
        verify(cardRepository).save(testCard);
    }
    
    @Test
    void deleteCard_Success() {
        when(cardRepository.findById(testCard.getCardNumber())).thenReturn(Optional.of(testCard));
        
        cardService.deleteCard(testCard.getCardNumber());
        
        verify(cardRepository).delete(testCard);
    }
    
    @Test
    void getCardsByAccountId_Success() {
        List<Card> cards = Arrays.asList(testCard);
        when(cardRepository.findByAccountId(testCard.getAccountId())).thenReturn(cards);
        when(cardMapper.toResponse(any(Card.class))).thenReturn(testResponse);
        
        List<CardResponse> result = cardService.getCardsByAccountId(testCard.getAccountId());
        
        assertThat(result).hasSize(1);
    }
    
    @Test
    void validateCardNumber_Valid() {
        when(luhnValidator.validateCardNumber(testCard.getCardNumber())).thenReturn(true);
        
        CardValidationResponse result = cardService.validateCardNumber(testCard.getCardNumber());
        
        assertThat(result.getIsValid()).isTrue();
        assertThat(result.getMessage()).contains("valid");
    }
    
    @Test
    void validateCardNumber_Invalid() {
        when(luhnValidator.validateCardNumber("1234567890123456")).thenReturn(false);
        
        CardValidationResponse result = cardService.validateCardNumber("1234567890123456");
        
        assertThat(result.getIsValid()).isFalse();
        assertThat(result.getMessage()).contains("invalid");
    }
    
    @Test
    void activateCard_Success() {
        when(cardRepository.findById(testCard.getCardNumber())).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        when(cardMapper.toResponse(testCard)).thenReturn(testResponse);
        
        CardResponse result = cardService.activateCard(testCard.getCardNumber());
        
        assertThat(result).isNotNull();
        verify(cardRepository).save(testCard);
    }
    
    @Test
    void blockCard_Success() {
        when(cardRepository.findById(testCard.getCardNumber())).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        when(cardMapper.toResponse(testCard)).thenReturn(testResponse);
        
        CardResponse result = cardService.blockCard(testCard.getCardNumber(), "Lost card");
        
        assertThat(result).isNotNull();
        verify(cardRepository).save(testCard);
    }
}
