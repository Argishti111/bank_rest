package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.repository.TransferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private CardService cardService;
    @Mock
    private TransferRepository transferRepository;

    @InjectMocks
    private TransferService transferService;

    private User user;
    private Card fromCard;
    private Card toCard;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).username("user").build();
        fromCard = Card.builder()
                .id(1L)
                .owner(user)
                .balance(BigDecimal.valueOf(1000))
                .status(CardStatus.ACTIVE)
                .expiryDate(LocalDate.now().plusYears(1))
                .build();
        toCard = Card.builder()
                .id(2L)
                .owner(user)
                .balance(BigDecimal.ZERO)
                .status(CardStatus.ACTIVE)
                .expiryDate(LocalDate.now().plusYears(1))
                .build();
    }

    @Test
    void transfer_success() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        when(cardService.findEntityById(1L)).thenReturn(fromCard);
        when(cardService.findEntityById(2L)).thenReturn(toCard);
        when(transferRepository.save(any())).thenAnswer(inv -> {
            var t = inv.getArgument(0, com.example.bankcards.entity.Transfer.class);
            t.setId(1L);
            return t;
        });

        var response = transferService.transfer(request, user);

        assertEquals(BigDecimal.valueOf(900), fromCard.getBalance());
        assertEquals(BigDecimal.valueOf(100), toCard.getBalance());
        assertEquals(1L, response.getFromCardId());
        assertEquals(2L, response.getToCardId());
        assertEquals(BigDecimal.valueOf(100), response.getAmount());
    }

    @Test
    void transfer_sameCard_throws() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(1L);
        request.setAmount(BigDecimal.valueOf(100));

        assertThrows(BadRequestException.class, () -> transferService.transfer(request, user));
        verify(transferRepository, never()).save(any());
    }

    @Test
    void transfer_insufficientBalance_throws() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(2000));

        when(cardService.findEntityById(1L)).thenReturn(fromCard);
        when(cardService.findEntityById(2L)).thenReturn(toCard);

        assertThrows(BadRequestException.class, () -> transferService.transfer(request, user));
        assertEquals(BigDecimal.valueOf(1000), fromCard.getBalance());
        verify(transferRepository, never()).save(any());
    }

    @Test
    void transfer_otherUserCard_throws() {
        User otherUser = User.builder().id(99L).build();
        toCard.setOwner(otherUser);

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        when(cardService.findEntityById(1L)).thenReturn(fromCard);
        when(cardService.findEntityById(2L)).thenReturn(toCard);

        assertThrows(ForbiddenException.class, () -> transferService.transfer(request, user));
    }
}
