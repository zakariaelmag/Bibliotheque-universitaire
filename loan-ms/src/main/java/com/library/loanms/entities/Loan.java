package com.library.loanms.entities;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Simples identifiants : Book et User vivent dans d'autres services.
    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private LocalDate loanDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status;

    // Vaut bookId tant que le livre est emprunté, puis null.
    // La contrainte unique interdit deux emprunts actifs du même livre (les null sont permis).
    @Column(unique = true)
    private Long activeBookId;

    // Empêche deux retours simultanés du même emprunt.
    @Version
    private Long version;

    public Loan(Long bookId, Long userId, LocalDate loanDate, LocalDate dueDate) {
        this.bookId = bookId;
        this.activeBookId = bookId;
        this.userId = userId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.status = LoanStatus.BORROWED;
    }

    public void markReturned(LocalDate date) {
        this.returnDate = date;
        this.activeBookId = null;
        this.status = LoanStatus.RETURNED;
    }
}
