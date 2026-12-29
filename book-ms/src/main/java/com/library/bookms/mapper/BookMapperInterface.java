package com.library.bookms.mapper;

import com.library.bookms.dto.BookRequestDTO;
import com.library.bookms.dto.BookResponseDTO;
import com.library.bookms.entity.Book;

public interface BookMapperInterface {

    Book requestDTOToBook(BookRequestDTO dto);

    BookResponseDTO bookToResponseDTO(Book book);

}
