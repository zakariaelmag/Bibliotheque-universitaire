package com.library.loanms.modele;

// Mêmes champs que BookResponseDTO de book-ms.
public record BookDto(Long id, String title, String author, String isbn,
                      Integer publicationYear, Boolean available) {
}
