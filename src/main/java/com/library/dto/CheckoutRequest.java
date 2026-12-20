package com.library.dto;

import jakarta.validation.constraints.NotNull;

public record CheckoutRequest(
        @NotNull(message = "patronId is required") Long patronId,
        @NotNull(message = "bookId is required") Long bookId
) {
}
