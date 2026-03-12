package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.util.EncryptionUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserService userService;
    @Mock
    private EncryptionUtil encryptionUtil;

    @InjectMocks
    private CardService cardService;

    private User adminUser;
    private User regularUser;
    private Card card;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L)
                .username("admin")
                .roles(Set.of(Role.builder().name("ROLE_ADMIN").build()))
                .build();
        regularUser = User.builder()
                .id(2L)
                .username("user")
                .roles(Set.of(Role.builder().name("ROLE_USER").build()))
                .build();
        card = Card.builder()
                .id(1L)
                .cardNumberLast4("1234")
                .owner(regularUser)
                .holderName("John Doe")
                .expiryDate(LocalDate.now().plusYears(1))
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(1000))
                .build();
    }

    @Test
    void create_success() {
        CardCreateRequest request = new CardCreateRequest();
        request.setCardNumber("1234567812345678");
        request.setOwnerId(2L);
        request.setHolderName("John Doe");
        request.setExpiryDate(LocalDate.now().plusYears(1));
        request.setInitialBalance(BigDecimal.ZERO);

        when(userService.findById(2L)).thenReturn(regularUser);
        when(encryptionUtil.encrypt(any())).thenReturn("encrypted");
        when(cardRepository.save(any())).thenAnswer(inv -> {
            Card c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        var response = cardService.create(request, adminUser);

        assertNotNull(response);
        assertEquals("John Doe", response.getHolderName());
        assertEquals(CardStatus.ACTIVE, response.getStatus());
        verify(cardRepository, times(1)).save(any());
    }

    @Test
    void block_byOwner_success() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(cardRepository.save(any())).thenReturn(card);

        var response = cardService.block(1L, regularUser);

        assertEquals(CardStatus.BLOCKED, card.getStatus());
        verify(cardRepository).save(card);
    }

    @Test
    void block_byNonOwner_throws() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        User otherUser = User.builder().id(99L).roles(Set.of()).build();

        assertThrows(ForbiddenException.class, () -> cardService.block(1L, otherUser));
        verify(cardRepository, never()).save(any());
    }

    @Test
    void block_alreadyBlocked_throws() {
        card.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        assertThrows(BadRequestException.class, () -> cardService.block(1L, regularUser));
    }
}
