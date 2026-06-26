// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.controller;

import com.expensetrackerapi.dto.request.LoginRequest;
import com.expensetrackerapi.dto.request.OtpRequest;
import com.expensetrackerapi.dto.request.ResetPasswordRequest;
import com.expensetrackerapi.dto.request.SignupRequest;
import com.expensetrackerapi.dto.response.ApiResponse;
import com.expensetrackerapi.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // POST /auth/signup  — creates account, returns token + otp in response
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(authService.signup(request)));
    }

    // POST /auth/verify  — verify account using OTP from signup response or email
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse> verifyAccount(@Valid @RequestBody OtpRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.verifyAccount(request)));
    }

    // POST /auth/login  — returns JWT token
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(request)));
    }

    // POST /auth/forgot-password?email=...  — sends reset OTP, also returns it in response
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(@RequestParam String email) {
        return ResponseEntity.ok(ApiResponse.success(authService.forgotPassword(email)));
    }

    // POST /auth/reset-password  — reset password using OTP
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.resetPassword(request)));
    }

    // POST /auth/resend-otp?email=...  — resend OTP for account that is not yet verified
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse> resendOtp(@RequestParam String email) {
        return ResponseEntity.ok(ApiResponse.success(authService.forgotPassword(email)));
    }
}
