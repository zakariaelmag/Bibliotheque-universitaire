package com.library.loanms.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.library.loanms.modele.BookAvailabilityUpdate;
import com.library.loanms.web.BookClient;
import com.library.loanms.modele.BookDto;
import com.library.loanms.dto.LoanRequest;
import com.library.loanms.dto.LoanResponse;
import com.library.loanms.entities.Loan;
import com.library.loanms.entities.LoanStatus;
import com.library.loanms.exception.BookNotFoundException;
import com.library.loanms.exception.BookServiceException;
import com.library.loanms.exception.BookUnavailableException;
import com.library.loanms.exception.LoanAlreadyReturnedException;
import com.library.loanms.exception.LoanNotFoundException;
import com.library.loanms.repositories.LoanRepository;

import feign.FeignException;

@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    private final LoanRepository repository;
    private final BookClient bookClient;
    private final TransactionTemplate transaction;
    private final Clock clock;
    private final int durationDays;

    public LoanService(LoanRepository repository, BookClient bookClient, TransactionTemplate transaction,
                       Clock clock, @Value("${loan.duration-days}") int durationDays) {
        this.repository = repository;
        this.bookClient = bookClient;
        this.transaction = transaction;
        this.clock = clock;
        this.durationDays = durationDays;
    }

    public LoanResponse borrow(LoanRequest request) {
        Long bookId = request.bookId();
        BookDto book = findBook(bookId);
        if (!Boolean.TRUE.equals(book.available())
                || repository.existsByBookIdAndStatus(bookId, LoanStatus.BORROWED)) {
            throw new BookUnavailableException(bookId);
        }

        AtomicBoolean reservationSent = new AtomicBoolean(false);
        try {
            // Si book-ms échoue, l'exception annule l'insertion.
            return transaction.execute(status -> {
                LocalDate today = LocalDate.now(clock);
                Loan loan = repository.saveAndFlush(
                        new Loan(bookId, request.userId(), today, today.plusDays(durationDays)));
                reservationSent.set(true);
                bookClient.updateAvailability(bookId, new BookAvailabilityUpdate(false));
                return LoanResponse.from(loan);
            });
        } catch (DataIntegrityViolationException ex) {
            // Une autre requête a emprunté ce livre entre-temps (index unique).
            throw new BookUnavailableException(bookId);
        } catch (RuntimeException ex) {
            if (reservationSent.get()) {
                releaseQuietly(bookId);
            }
            if (ex instanceof FeignException) {
                throw new BookServiceException(ex);
            }
            throw ex;
        }
    }

    public List<LoanResponse> findAll() {
        return repository.findAll().stream().map(this::withBook).toList();
    }

    public LoanResponse findById(Long id) {
        return withBook(getLoan(id));
    }

    public List<LoanResponse> findByUser(Long userId) {
        return repository.findByUserId(userId).stream().map(this::withBook).toList();
    }

    public LoanResponse returnBook(Long id) {
        try {
            return transaction.execute(status -> {
                Loan loan = getLoan(id);
                if (loan.getStatus() == LoanStatus.RETURNED) {
                    throw new LoanAlreadyReturnedException(id);
                }
                loan.markReturned(LocalDate.now(clock));
                repository.saveAndFlush(loan);
                try {
                    bookClient.updateAvailability(loan.getBookId(), new BookAvailabilityUpdate(true));
                } catch (FeignException.NotFound ex) {
                    log.warn("Livre {} supprimé de book-ms, retour accepté", loan.getBookId());
                }
                return LoanResponse.from(loan);
            });
        } catch (OptimisticLockingFailureException ex) {
            throw new LoanAlreadyReturnedException(id);
        } catch (FeignException ex) {
            throw new BookServiceException(ex);
        }
    }

    // La consultation reste possible si book-ms est en panne : book vaut alors null.
    private LoanResponse withBook(Loan loan) {
        LoanResponse response = LoanResponse.from(loan);
        try {
            return response.withBook(bookClient.getBook(loan.getBookId()));
        } catch (FeignException ex) {
            log.warn("Détails du livre {} indisponibles", loan.getBookId());
            return response;
        }
    }

    private Loan getLoan(Long id) {
        return repository.findById(id).orElseThrow(() -> new LoanNotFoundException(id));
    }

    private BookDto findBook(Long bookId) {
        try {
            return bookClient.getBook(bookId);
        } catch (FeignException.NotFound ex) {
            throw new BookNotFoundException(bookId);
        } catch (FeignException ex) {
            throw new BookServiceException(ex);
        }
    }

    // Compensation : la réponse a pu se perdre alors que book-ms avait modifié le livre.
    private void releaseQuietly(Long bookId) {
        try {
            bookClient.updateAvailability(bookId, new BookAvailabilityUpdate(true));
        } catch (FeignException ex) {
            log.error("Impossible de libérer le livre {} : à vérifier dans book-ms", bookId, ex);
        }
    }
}
