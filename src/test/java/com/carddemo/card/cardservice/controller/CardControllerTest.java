package com.carddemo.card.cardservice.controller;

import com.carddemo.card.cardservice.model.dto.*;
import com.carddemo.card.cardservice.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CardController.class)
class CardControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private CardService cardService;
    
    private CardRequest testRequest;
    private CardResponse testResponse;
    
    @BeforeEach
    void setUp() {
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
    void issueCard_Success() throws Exception {
        when(cardService.issueCard(any(CardRequest.class))).thenReturn(testResponse);
        
        mockMvc.perform(post("/cards")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cardNumber").value(testResponse.getCardNumber()));
    }
    
    @Test
    void getCardByNumber_Success() throws Exception {
        when(cardService.getCardByNumber(anyString())).thenReturn(testResponse);
        
        mockMvc.perform(get("/cards/{cardNumber}", "4000123456789010"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardNumber").value(testResponse.getCardNumber()));
    }
    
    @Test
    void getAllCards_Success() throws Exception {
        List<CardResponse> cards = Arrays.asList(testResponse);
        when(cardService.getAllCards()).thenReturn(cards);
        
        mockMvc.perform(get("/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cardNumber").value(testResponse.getCardNumber()));
    }
    
    @Test
    void updateCard_Success() throws Exception {
        CardUpdateRequest updateRequest = CardUpdateRequest.builder()
                .embossedName("JOHN DOE JR")
                .build();
        
        when(cardService.updateCard(anyString(), any(CardUpdateRequest.class))).thenReturn(testResponse);
        
        mockMvc.perform(put("/cards/{cardNumber}", "4000123456789010")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk());
    }
    
    @Test
    void updateCardStatus_Success() throws Exception {
        CardStatusUpdateRequest statusRequest = CardStatusUpdateRequest.builder()
                .activeStatus("B")
                .reason("Lost card")
                .build();
        
        when(cardService.updateCardStatus(anyString(), any(CardStatusUpdateRequest.class))).thenReturn(testResponse);
        
        mockMvc.perform(put("/cards/{cardNumber}/status", "4000123456789010")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusRequest)))
                .andExpect(status().isOk());
    }
    
    @Test
    void deleteCard_Success() throws Exception {
        mockMvc.perform(delete("/cards/{cardNumber}", "4000123456789010"))
                .andExpect(status().isNoContent());
    }
    
    @Test
    void getCardsByAccountId_Success() throws Exception {
        List<CardResponse> cards = Arrays.asList(testResponse);
        when(cardService.getCardsByAccountId(any(Long.class))).thenReturn(cards);
        
        mockMvc.perform(get("/cards/account/{accountId}", 10000000001L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountId").value(testResponse.getAccountId()));
    }
    
    @Test
    void validateCardNumber_Success() throws Exception {
        CardValidationResponse validationResponse = CardValidationResponse.builder()
                .cardNumber("************9010")
                .isValid(true)
                .message("Card number is valid")
                .build();
        
        when(cardService.validateCardNumber(anyString())).thenReturn(validationResponse);
        
        mockMvc.perform(post("/cards/{cardNumber}/validate", "4000123456789010"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true));
    }
    
    @Test
    void activateCard_Success() throws Exception {
        when(cardService.activateCard(anyString())).thenReturn(testResponse);
        
        mockMvc.perform(post("/cards/{cardNumber}/activate", "4000123456789010"))
                .andExpect(status().isOk());
    }
    
    @Test
    void blockCard_Success() throws Exception {
        when(cardService.blockCard(anyString(), anyString())).thenReturn(testResponse);
        
        mockMvc.perform(post("/cards/{cardNumber}/block", "4000123456789010")
                .param("reason", "Lost card"))
                .andExpect(status().isOk());
    }
}
