// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.service;

import com.expensetrackerapi.dto.request.LoginRequest;
import com.expensetrackerapi.dto.request.OtpRequest;
import com.expensetrackerapi.dto.request.ResetPasswordRequest;
import com.expensetrackerapi.dto.request.SignupRequest;
import com.expensetrackerapi.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse signup(SignupRequest request);

    String verifyAccount(OtpRequest request);

    AuthResponse login(LoginRequest request);

    String forgotPassword(String email);

    String resetPassword(ResetPasswordRequest request);
}
