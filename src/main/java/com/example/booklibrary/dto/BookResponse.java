package com.example.booklibrary.dto;

/**
 * Response payload returned to the API caller.
 * Includes all book fields including availability status.
 */
public record BookResponse(
    Long id,
    String title,
    String author,
    String isbn,
    String genre,
    Integer publishedYear,
    boolean available
) {
}
