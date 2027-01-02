package com.library.loanms.web;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.library.loanms.modele.BookAvailabilityUpdate;
import com.library.loanms.modele.BookDto;

@FeignClient(name = "book-ms", url = "${book-ms.url:}")
public interface BookClient {

    @GetMapping("/api/books/{id}")
    BookDto getBook(@PathVariable("id") Long id);

    @PutMapping("/api/books/{id}")
    BookDto updateAvailability(@PathVariable("id") Long id, @RequestBody BookAvailabilityUpdate update);
}
