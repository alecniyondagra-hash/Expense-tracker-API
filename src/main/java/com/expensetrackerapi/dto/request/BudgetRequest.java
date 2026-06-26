// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class BudgetRequest {

    @NotNull(message = "Budget limit is required")
    @Positive(message = "Budget must be a positive number")
    private Double budgetLimit;
}
