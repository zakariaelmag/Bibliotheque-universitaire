package com.library.loanms.exception;

public class LoanNotFoundException extends RuntimeException {

    public LoanNotFoundException(Long id) {
        super("Emprunt introuvable : " + id);
    }
}
