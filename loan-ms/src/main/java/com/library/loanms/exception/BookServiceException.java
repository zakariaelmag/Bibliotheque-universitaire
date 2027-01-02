package com.library.loanms.exception;

public class BookServiceException extends RuntimeException {

    public BookServiceException(Throwable cause) {
        super("book-ms est indisponible ou a répondu avec une erreur", cause);
    }
}
