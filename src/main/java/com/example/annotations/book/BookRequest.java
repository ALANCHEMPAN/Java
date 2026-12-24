package com.example.annotations.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 120) String author,
        @NotBlank @Size(max = 20) String isbn
) {
}
