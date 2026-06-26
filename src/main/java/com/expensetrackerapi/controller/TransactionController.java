// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.controller;

import com.expensetrackerapi.dto.request.TransactionRequest;
import com.expensetrackerapi.dto.response.ApiResponse;
import com.expensetrackerapi.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // POST /transactions
    @PostMapping
    public ResponseEntity<ApiResponse> addTransaction(
            @Valid @RequestBody TransactionRequest request,
            Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(transactionService.addTransaction(auth.getName(), request)));
    }

    // GET /transactions — also handles ?category=... and ?start_date=...&end_date=...
    @GetMapping
    public ResponseEntity<ApiResponse> getTransactions(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start_date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end_date,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.filterTransactions(auth.getName(), category, start_date, end_date)));
    }

    // GET /transactions/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getTransaction(@PathVariable Integer id, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getTransactionById(auth.getName(), id)));
    }

    // PATCH /transactions/{id}
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse> updateTransaction(
            @PathVariable Integer id,
            @RequestBody TransactionRequest request,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.updateTransaction(auth.getName(), id, request)));
    }

    // DELETE /transactions/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTransaction(@PathVariable Integer id, Authentication auth) {
        transactionService.deleteTransaction(auth.getName(), id);
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("message", "Transaction deleted successfully.")));
    }
}
