package com.library.dto;

import com.library.domain.MembershipType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Used for both create and update.
 * {@code membershipType} defaults to STANDARD on create and is left unchanged on update when null;
 * {@code active} defaults to true on create and is left unchanged on update when null.
 */
public record PatronRequest(
        @NotBlank(message = "name is required")
        @Size(max = 255)
        String name,

        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        String email,

        MembershipType membershipType,

        Boolean active
) {
}
