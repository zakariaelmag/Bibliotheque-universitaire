package com.library.loanms.exception;

public class BookUnavailableException extends RuntimeException {

    public BookUnavailableException(Long id) {
        super("Livre indisponible : " + id);
    }
}
