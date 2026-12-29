package com.library.bookms;

import com.library.bookms.entity.Book;
import com.library.bookms.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class BookMsApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookMsApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(BookRepository bookRepository) {
        return args -> {
            if (bookRepository.count() == 0) {
                bookRepository.saveAll(List.of(
                        new Book(null, "Clean Code", "Robert C. Martin", "9780132350884", 2008, true),
                        new Book(null, "Effective Java", "Joshua Bloch", "9780134685991", 2018, true),
                        new Book(null, "Head First Java", "Kathy Sierra", "9780596009205", 2005, true)
                ));
            }
        };
    }

}
