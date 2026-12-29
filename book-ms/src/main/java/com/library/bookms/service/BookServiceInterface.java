package com.library.bookms.service;

import com.library.bookms.dto.BookRequestDTO;
import com.library.bookms.dto.BookResponseDTO;

import java.util.List;

public interface BookServiceInterface {

    List<BookResponseDTO> getAllBooks();

    BookResponseDTO getBookById(Long id);

    BookResponseDTO createBook(BookRequestDTO dto);

    BookResponseDTO updateBook(Long id, BookRequestDTO dto);

    void deleteBook(Long id);

}
