// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.controller;

import com.expensetrackerapi.dto.response.ApiResponse;
import com.expensetrackerapi.exception.ResourceNotFoundException;
import com.expensetrackerapi.model.User;
import com.expensetrackerapi.repository.TransactionRepository;
import com.expensetrackerapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    // GET /summary
    @GetMapping
    public ResponseEntity<ApiResponse> getSummary(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Double totalIncome = transactionRepository.sumIncomeByUser(user);
        Double totalExpenses = transactionRepository.sumExpensesByUser(user);
        Double balance = totalIncome - totalExpenses;

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "total_income", totalIncome,
                "total_expenses", totalExpenses,
                "balance", balance
        )));
    }
}
