// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.service.impl;

import com.expensetrackerapi.dto.request.LoginRequest;
import com.expensetrackerapi.dto.request.OtpRequest;
import com.expensetrackerapi.dto.request.ResetPasswordRequest;
import com.expensetrackerapi.dto.request.SignupRequest;
import com.expensetrackerapi.dto.response.AuthResponse;
import com.expensetrackerapi.exception.BadRequestException;
import com.expensetrackerapi.exception.ResourceNotFoundException;
import com.expensetrackerapi.model.Role;
import com.expensetrackerapi.model.User;
import com.expensetrackerapi.repository.UserRepository;
import com.expensetrackerapi.service.AuthService;
import com.expensetrackerapi.service.EmailService;
import com.expensetrackerapi.utils.JwtUtils;
import com.expensetrackerapi.utils.OtpUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final EmailService emailService;

    @Override
    public AuthResponse signup(SignupRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        // Generate 6-digit OTP
        String otp = OtpUtils.generateOtp();

        // Build new user
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(Role.USER)
                .otp(otp)
                .otpExpiry(LocalDateTime.now().plusMinutes(10))
                .verified(false)
                .active(true)
                .build();

        userRepository.save(user);

        // Try to send OTP email — does not crash app if Gmail is not configured
        try {
            emailService.sendOtp(user.getEmail(), otp, "Verify your Expense Tracker account");
        } catch (Exception e) {
            // Email failed — OTP is still returned in the response for Postman testing
            System.out.println("[DEV] Email not sent. OTP for " + user.getEmail() + " is: " + otp);
        }

        // Generate JWT token
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtils.generateToken(userDetails);

        return AuthResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .token(token)
                .otp(otp)   // Always returned in response so Postman testing works without email
                .build();
    }

    @Override
    public String verifyAccount(OtpRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getOtp() == null) {
            throw new BadRequestException("No OTP found. Please sign up again or request a new OTP.");
        }

        if (!user.getOtp().equals(request.getOtp())) {
            throw new BadRequestException("Invalid OTP");
        }

        if (LocalDateTime.now().isAfter(user.getOtpExpiry())) {
            throw new BadRequestException("OTP has expired. Please request a new one.");
        }

        user.setVerified(true);
        user.setOtp(null);
        user.setOtpExpiry(null);
        userRepository.save(user);

        return "Account verified successfully";
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new BadRequestException("Your account has been deactivated. Contact admin.");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtils.generateToken(userDetails);

        return AuthResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .token(token)
                .build();
    }

    @Override
    public String forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String otp = OtpUtils.generateOtp();
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);

        try {
            emailService.sendOtp(email, otp, "Reset your Expense Tracker password");
        } catch (Exception e) {
            System.out.println("[DEV] Email not sent. Reset OTP for " + email + " is: " + otp);
        }

        // Return OTP in response so it works even without email
        return "OTP sent. Your OTP is: " + otp;
    }

    @Override
    public String resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getOtp() == null) {
            throw new BadRequestException("No OTP found. Please request a new one.");
        }

        if (!user.getOtp().equals(request.getOtp())) {
            throw new BadRequestException("Invalid OTP");
        }

        if (LocalDateTime.now().isAfter(user.getOtpExpiry())) {
            throw new BadRequestException("OTP has expired. Please request a new one.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setOtp(null);
        user.setOtpExpiry(null);
        userRepository.save(user);

        return "Password reset successfully";
    }
}
