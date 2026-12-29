package com.library.bookms.mapper;

import com.library.bookms.dto.BookRequestDTO;
import com.library.bookms.dto.BookResponseDTO;
import com.library.bookms.entity.Book;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class BookMapper implements BookMapperInterface {

    @Override
    public Book requestDTOToBook(BookRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Book book = new Book();
        BeanUtils.copyProperties(dto, book);
        return book;
    }

    @Override
    public BookResponseDTO bookToResponseDTO(Book book) {
        if (book == null) {
            return null;
        }
        BookResponseDTO responseDTO = new BookResponseDTO();
        BeanUtils.copyProperties(book, responseDTO);
        responseDTO.setId(book.getId());
        return responseDTO;
    }

}
