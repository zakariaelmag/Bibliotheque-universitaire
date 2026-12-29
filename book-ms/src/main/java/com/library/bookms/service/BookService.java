package com.library.bookms.service;

import com.library.bookms.dto.BookRequestDTO;
import com.library.bookms.dto.BookResponseDTO;
import com.library.bookms.entity.Book;
import com.library.bookms.exception.BookNotFoundException;
import com.library.bookms.mapper.BookMapperInterface;
import com.library.bookms.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService implements BookServiceInterface {

    private final BookRepository bookRepository;
    private final BookMapperInterface bookMapper;

    public BookService(BookRepository bookRepository, BookMapperInterface bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    public List<BookResponseDTO> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(bookMapper::bookToResponseDTO)
                .toList();
    }

    @Override
    public BookResponseDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        return bookMapper.bookToResponseDTO(book);
    }

    @Override
    public BookResponseDTO createBook(BookRequestDTO dto) {
        Book book = bookMapper.requestDTOToBook(dto);
        book.setId(null);
        Book savedBook = bookRepository.save(book);
        return bookMapper.bookToResponseDTO(savedBook);
    }

    @Override
    public BookResponseDTO updateBook(Long id, BookRequestDTO dto) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        if (dto.getTitle() != null) {
            existingBook.setTitle(dto.getTitle());
        }
        if (dto.getAuthor() != null) {
            existingBook.setAuthor(dto.getAuthor());
        }
        if (dto.getIsbn() != null) {
            existingBook.setIsbn(dto.getIsbn());
        }
        if (dto.getPublicationYear() != null) {
            existingBook.setPublicationYear(dto.getPublicationYear());
        }
        if (dto.getAvailable() != null) {
            existingBook.setAvailable(dto.getAvailable());
        }
        Book updatedBook = bookRepository.save(existingBook);
        return bookMapper.bookToResponseDTO(updatedBook);
    }

    @Override
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }

}
