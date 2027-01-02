package com.library.loanms.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.library.loanms.entities.Loan;
import com.library.loanms.entities.LoanStatus;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    // findById, findAll et saveAndFlush sont hérités de JpaRepository.
    List<Loan> findByUserId(Long userId);

    List<Loan> findByBookId(Long bookId);

    boolean existsByBookIdAndStatus(Long bookId, LoanStatus status);
}
