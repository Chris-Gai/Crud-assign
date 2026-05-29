package com.evait.library.service;

import com.evait.library.config.TransactionManager;
import com.evait.library.dao.BookDAO;
import com.evait.library.dao.LoanDAO;
import com.evait.library.exception.ValidationException;
import com.evait.library.model.Book;
import com.evait.library.model.Loan;

import java.time.LocalDate;
import java.util.List;

/*
 * LoanService — business logic for book loans.
 *
 * Transaction management is delegated entirely to TransactionManager.
 * This class imports zero java.sql types — it satisfies the Golden Rule.
 *
 * Checkout requires two atomic writes (INSERT loan + UPDATE book availability).
 * Return requires the same pair in reverse. The TransactionManager opens one
 * Connection, runs the lambda, then commits or rolls back. This Service
 * never sees the Connection object.
 */
public class LoanService {

    private final LoanDAO loanDAO;
    private final BookDAO bookDAO;
    private final BookService bookService;
    private final TransactionManager txManager;

    public LoanService(LoanDAO loanDAO, BookDAO bookDAO,
                       BookService bookService, TransactionManager txManager) {
        this.loanDAO     = loanDAO;
        this.bookDAO     = bookDAO;
        this.bookService = bookService;
        this.txManager   = txManager;
    }

    // ── CHECKOUT (atomic) ─────────────────────────────────────────────────────

    public Loan checkout(int bookId, String borrowerName) {
        Book book = bookService.getById(bookId);
        if (!book.isAvailable())
            throw new ValidationException("Book '" + book.getTitle() + "' is not available for loan");
        if (borrowerName == null || borrowerName.isBlank())
            throw new ValidationException("Borrower name is required");

        Loan loan = new Loan(bookId, borrowerName.trim(), LocalDate.now());

        txManager.execute(conn -> {
            loanDAO.save(loan, conn);                     // INSERT loan
            bookDAO.setAvailability(bookId, false, conn); // UPDATE book
        });

        return loan;
    }

    // ── RETURN (atomic) ───────────────────────────────────────────────────────

    public void returnBook(int loanId) {
        Loan loan = loanDAO.findById(loanId)
            .orElseThrow(() -> new ValidationException("No loan found with id " + loanId));
        if (loan.getReturnDate() != null)
            throw new ValidationException("Loan id=" + loanId + " has already been returned");

        txManager.execute(conn -> {
            loanDAO.returnLoan(loanId, conn);                      // UPDATE loan
            bookDAO.setAvailability(loan.getBookId(), true, conn); // UPDATE book
        });
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    public List<Loan> listAll()          { return loanDAO.findAll(); }
    public List<Loan> listOutstanding()  { return loanDAO.findOutstanding(); }
    public List<Loan> listByBook(int id) { bookService.getById(id); return loanDAO.findByBookId(id); }

    public Loan getById(int id) {
        return loanDAO.findById(id)
            .orElseThrow(() -> new ValidationException("No loan found with id " + id));
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public void delete(int id) {
        getById(id);
        loanDAO.deleteById(id);
    }
}
