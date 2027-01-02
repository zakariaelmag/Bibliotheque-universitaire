package com.library.loanms.dto;

import java.time.LocalDate;

import com.library.loanms.entities.Loan;
import com.library.loanms.entities.LoanStatus;
import com.library.loanms.modele.BookDto;

public record LoanResponse(Long id, Long bookId, Long userId, LocalDate loanDate,
                           LocalDate dueDate, LocalDate returnDate, LoanStatus status,
                           BookDto book) {

    public static LoanResponse from(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getBookId(), loan.getUserId(),
                loan.getLoanDate(), loan.getDueDate(), loan.getReturnDate(), loan.getStatus(), null);
    }

    public LoanResponse withBook(BookDto book) {
        return new LoanResponse(id, bookId, userId, loanDate, dueDate, returnDate, status, book);
    }
}
