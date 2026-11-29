package com.aio.plate.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** What a new owner submits to sign up. There is no role: sign-up always creates an owner. */
public record NewAccount(
        @NotBlank(message = "Name is required") @Size(max = 60, message = "Name is too long")
                String name,
        @NotNull(message = "CNIC is required")
                @Pattern(
                        regexp = "\\d{5}-\\d{7}-\\d",
                        message = "CNIC must look like 12345-1234567-1")
                String cnic,
        @NotNull(message = "Password is required")
                @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters")
                String password) {}
