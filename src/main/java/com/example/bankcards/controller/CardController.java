package com.example.bankcards.controller;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.PageResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer")
@Tag(name = "Cards", description = "Card management")
public class CardController {

    private final CardService cardService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create card (Admin)")
    public ResponseEntity<CardResponse> create(@Valid @RequestBody CardCreateRequest request) {
        User user = SecurityUtil.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.create(request, user));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get card by ID")
    public ResponseEntity<CardResponse> getById(@PathVariable Long id) {
        User user = SecurityUtil.getCurrentUser();
        return ResponseEntity.ok(cardService.getById(id, user));
    }

    @GetMapping
    @Operation(summary = "List cards (filtered, paginated)")
    public PageResponse<CardResponse> list(
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) CardStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User user = SecurityUtil.getCurrentUser();
        boolean adminView = user.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equals(r.getName()));
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return cardService.findAll(ownerId, status, search, adminView, user, pageable);
    }

    @PostMapping("/{id}/block")
    @Operation(summary = "Block card")
    public ResponseEntity<CardResponse> block(@PathVariable Long id) {
        User user = SecurityUtil.getCurrentUser();
        return ResponseEntity.ok(cardService.block(id, user));
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate card (Admin)")
    public ResponseEntity<CardResponse> activate(@PathVariable Long id) {
        User user = SecurityUtil.getCurrentUser();
        return ResponseEntity.ok(cardService.activate(id, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete card (Admin)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        User user = SecurityUtil.getCurrentUser();
        cardService.delete(id, user);
        return ResponseEntity.noContent().build();
    }
}
