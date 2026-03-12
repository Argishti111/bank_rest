package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.TransferService;
import com.example.bankcards.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
@SecurityRequirement(name = "Bearer")
@Tag(name = "Transfers", description = "Transfer between own cards")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    @Operation(summary = "Transfer between own cards")
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {
        User user = SecurityUtil.getCurrentUser();
        return ResponseEntity.ok(transferService.transfer(request, user));
    }
}
