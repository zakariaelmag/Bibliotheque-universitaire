package com.library.loanms.exception;

public class LoanAlreadyReturnedException extends RuntimeException {

    public LoanAlreadyReturnedException(Long id) {
        super("Emprunt déjà retourné : " + id);
    }
}
