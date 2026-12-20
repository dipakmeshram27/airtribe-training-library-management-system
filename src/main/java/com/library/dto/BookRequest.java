package com.library.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "isbn is required")
        @Pattern(regexp = "^[0-9Xx\\- ]{10,17}$", message = "isbn must be a valid ISBN-10 or ISBN-13")
        String isbn,

        @NotBlank(message = "title is required")
        @Size(max = 255)
        String title,

        @NotBlank(message = "author is required")
        @Size(max = 255)
        String author,

        @NotNull(message = "publicationYear is required")
        @Min(value = 1000, message = "publicationYear must be >= 1000")
        @Max(value = 2100, message = "publicationYear must be <= 2100")
        Integer publicationYear,

        @NotNull(message = "copies is required")
        @Min(value = 1, message = "copies must be at least 1")
        Integer copies
) {
}
