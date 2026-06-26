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
public class ApiResponse {

    private String status;
    private Object data;
    private String error;

    public static ApiResponse success(Object data) {
        return ApiResponse.builder()
                .status("success")
                .data(data)
                .build();
    }

    public static ApiResponse error(String message) {
        return ApiResponse.builder()
                .status("error")
                .error(message)
                .build();
    }
}
