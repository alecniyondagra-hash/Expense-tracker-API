// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {
    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private String token;
    // Included in response so you can verify even without email configured
    private String otp;
}
