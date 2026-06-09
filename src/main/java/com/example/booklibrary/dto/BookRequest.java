package com.example.booklibrary.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for creating or updating a book.
 * Uses a Java record for a compact, immutable data carrier.
 */
public record BookRequest(

    @NotBlank(message = "Title is required")
    String title,

    @NotBlank(message = "Author is required")
    String author,

    @NotBlank(message = "ISBN is required")
    String isbn,

    String genre,

    @Min(value = 1000, message = "Published year must be a valid 4-digit year")
    @Max(value = 2100, message = "Published year must be a valid 4-digit year")
    Integer publishedYear

) {
}
