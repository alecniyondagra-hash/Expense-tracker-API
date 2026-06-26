// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.controller;

import com.expensetrackerapi.dto.request.BudgetRequest;
import com.expensetrackerapi.dto.response.ApiResponse;
import com.expensetrackerapi.exception.ResourceNotFoundException;
import com.expensetrackerapi.model.User;
import com.expensetrackerapi.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final UserRepository userRepository;

    // POST /budget — set budget limit
    @PostMapping
    public ResponseEntity<ApiResponse> setBudget(
            @Valid @RequestBody BudgetRequest request,
            Authentication auth) {

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setBudgetLimit(request.getBudgetLimit());
        userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.success(
                Map.of("message", "Budget set to " + request.getBudgetLimit())));
    }

    // GET /budget — get current budget
    @GetMapping
    public ResponseEntity<ApiResponse> getBudget(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return ResponseEntity.ok(ApiResponse.success(
                Map.of("budget_limit", user.getBudgetLimit() != null ? user.getBudgetLimit() : 0.0)));
    }
}
