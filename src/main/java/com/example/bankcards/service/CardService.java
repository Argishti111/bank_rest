package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.PageResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.util.CardNumberMasker;
import com.example.bankcards.util.EncryptionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserService userService;
    private final EncryptionUtil encryptionUtil;

    @Transactional
    public CardResponse create(CardCreateRequest request, User currentUser) {
        User owner = userService.findById(request.getOwnerId());
        String last4 = request.getCardNumber().substring(12);
        String encrypted = encryptionUtil.encrypt(request.getCardNumber());

        Card card = Card.builder()
                .cardNumberEncrypted(encrypted)
                .cardNumberLast4(last4)
                .owner(owner)
                .holderName(request.getHolderName())
                .expiryDate(request.getExpiryDate())
                .status(effectiveStatus(request.getExpiryDate(), CardStatus.ACTIVE))
                .balance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO)
                .build();
        card = cardRepository.save(card);
        return toResponse(card);
    }

    @Transactional(readOnly = true)
    public Card findEntityById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card", id));
    }

    @Transactional(readOnly = true)
    public CardResponse getById(Long id, User currentUser) {
        Card card = findEntityById(id);
        checkAccess(card, currentUser);
        return toResponse(card);
    }

    @Transactional(readOnly = true)
    public PageResponse<CardResponse> findAll(Long ownerId, CardStatus status, String search,
                                              boolean adminView, User currentUser, Pageable pageable) {
        String searchNorm = (search != null && search.isBlank()) ? null : search;
        Page<Card> page;
        if (adminView) {
            page = cardRepository.findAllWithFilters(ownerId, status, searchNorm, pageable);
        } else {
            page = cardRepository.findByOwnerWithFilters(
                    currentUser.getId(), status, searchNorm, pageable);
        }
        return PageResponse.<CardResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Transactional
    public CardResponse block(Long id, User currentUser) {
        Card card = findEntityById(id);
        checkAccess(card, currentUser);
        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new BadRequestException("Card is already blocked");
        }
        if (isExpired(card)) {
            throw new BadRequestException("Cannot block expired card");
        }
        card.setStatus(CardStatus.BLOCKED);
        card = cardRepository.save(card);
        return toResponse(card);
    }

    @Transactional
    public CardResponse activate(Long id, User currentUser) {
        Card card = findEntityById(id);
        checkAdminAccess(currentUser);
        if (card.getStatus() == CardStatus.ACTIVE) {
            throw new BadRequestException("Card is already active");
        }
        if (isExpired(card)) {
            throw new BadRequestException("Cannot activate expired card");
        }
        card.setStatus(CardStatus.ACTIVE);
        card = cardRepository.save(card);
        return toResponse(card);
    }

    @Transactional
    public void delete(Long id, User currentUser) {
        Card card = findEntityById(id);
        checkAdminAccess(currentUser);
        cardRepository.delete(card);
    }

    @Transactional
    public void updateExpiredStatus() {
        cardRepository.findAll().stream()
                .filter(this::isExpired)
                .filter(c -> c.getStatus() == CardStatus.ACTIVE)
                .forEach(card -> {
                    card.setStatus(CardStatus.EXPIRED);
                    cardRepository.save(card);
                });
    }

    void checkAccess(Card card, User currentUser) {
        if (card.getOwner().getId().equals(currentUser.getId())) return;
        if (currentUser.getRoles().stream().anyMatch(r -> "ROLE_ADMIN".equals(r.getName()))) return;
        throw new ForbiddenException("Access denied to this card");
    }

    void checkAdminAccess(User currentUser) {
        if (currentUser.getRoles().stream().noneMatch(r -> "ROLE_ADMIN".equals(r.getName()))) {
            throw new ForbiddenException("Admin access required");
        }
    }

    CardStatus effectiveStatus(LocalDate expiryDate, CardStatus stored) {
        if (expiryDate != null && expiryDate.isBefore(LocalDate.now())) {
            return CardStatus.EXPIRED;
        }
        return stored;
    }

    boolean isExpired(Card card) {
        return card.getExpiryDate() != null && card.getExpiryDate().isBefore(LocalDate.now());
    }

    private CardResponse toResponse(Card card) {
        CardStatus status = isExpired(card) ? CardStatus.EXPIRED : card.getStatus();
        return CardResponse.builder()
                .id(card.getId())
                .cardNumberMasked(CardNumberMasker.mask(card.getCardNumberLast4()))
                .ownerId(card.getOwner().getId())
                .ownerUsername(card.getOwner().getUsername())
                .holderName(card.getHolderName())
                .expiryDate(card.getExpiryDate())
                .status(status)
                .balance(card.getBalance())
                .createdAt(card.getCreatedAt())
                .build();
    }
}
