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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    // GET /admin/users — view all users
    @GetMapping("/users")
    public ResponseEntity<ApiResponse> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(userRepository.findAll()));
    }

    // PATCH /admin/users/{id}/activate — activate a user
    @PatchMapping("/users/{id}/activate")
    public ResponseEntity<ApiResponse> activateUser(@PathVariable Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(true);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("message", "User activated successfully")));
    }

    // PATCH /admin/users/{id}/deactivate — deactivate a user
    @PatchMapping("/users/{id}/deactivate")
    public ResponseEntity<ApiResponse> deactivateUser(@PathVariable Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(false);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("message", "User deactivated successfully")));
    }

    // GET /admin/transactions — view all transactions in system
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse> getAllTransactions() {
        return ResponseEntity.ok(ApiResponse.success(transactionRepository.findAll()));
    }
}
