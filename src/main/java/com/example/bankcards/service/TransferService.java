package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CardService cardService;
    private final TransferRepository transferRepository;

    @Transactional
    public TransferResponse transfer(TransferRequest request, User currentUser) {
        if (request.getFromCardId().equals(request.getToCardId())) {
            throw new BadRequestException("Source and target cards must be different");
        }

        Card fromCard = cardService.findEntityById(request.getFromCardId());
        Card toCard = cardService.findEntityById(request.getToCardId());

        if (!fromCard.getOwner().getId().equals(currentUser.getId()) ||
                !toCard.getOwner().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Both cards must belong to you");
        }

        if (isExpired(fromCard) || fromCard.getStatus() == CardStatus.BLOCKED) {
            throw new BadRequestException("Source card is not active");
        }
        if (isExpired(toCard) || toCard.getStatus() == CardStatus.BLOCKED) {
            throw new BadRequestException("Target card is not active");
        }

        BigDecimal amount = request.getAmount();
        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));

        Transfer transfer = Transfer.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(amount)
                .executedAt(LocalDateTime.now())
                .build();
        transfer = transferRepository.save(transfer);

        return TransferResponse.builder()
                .id(transfer.getId())
                .fromCardId(fromCard.getId())
                .toCardId(toCard.getId())
                .amount(amount)
                .executedAt(transfer.getExecutedAt())
                .build();
    }

    private boolean isExpired(Card card) {
        return card.getExpiryDate() != null &&
                card.getExpiryDate().isBefore(LocalDate.now());
    }
}
