package com.example.annotations.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookTitlePatch(
        @NotBlank @Size(max = 160) String title
) {
}
