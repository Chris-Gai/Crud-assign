package com.evait.library.ui;

import com.evait.library.exception.ValidationException;
import com.evait.library.model.Loan;
import com.evait.library.service.LoanService;
import com.evait.library.util.AuditLogger;
import com.evait.library.util.BackgroundTaskService;

import java.util.List;
import java.util.Scanner;

/*
 * LoanMenu — console UI for all Loan operations.
 * Checkout and return are the most critical flows — they use
 * transactions internally (in LoanService) so the user sees a
 * single confirm/fail result, never a half-applied state.
 */
public class LoanMenu {

    private static final int PAGE_SIZE = 10;

    private final LoanService loanService;
    private final BackgroundTaskService backgroundTaskService;
    private final Scanner scanner;

    public LoanMenu(LoanService loanService, BackgroundTaskService backgroundTaskService,
                    Scanner scanner) {
        this.loanService           = loanService;
        this.backgroundTaskService = backgroundTaskService;
        this.scanner               = scanner;
    }

    public void show() {
        boolean inMenu = true;
        while (inMenu) {
            ConsoleUtils.printHeader("LOANS");
            System.out.println("  1. List all loans");
            System.out.println("  2. List outstanding loans (not yet returned)");
            System.out.println("  3. Find loan by ID");
            System.out.println("  4. Checkout book (new loan)");
            System.out.println("  5. Return book");
            System.out.println("  6. Delete loan record");
            System.out.println("  7. Export loans to CSV (background)");
            System.out.println("  0. Back to main menu");

            int choice = ConsoleUtils.readInt(scanner, "\n  Choose: ");
            try {
                switch (choice) {
                    case 1 -> listAll();
                    case 2 -> listOutstanding();
                    case 3 -> findById();
                    case 4 -> checkout();
                    case 5 -> returnBook();
                    case 6 -> delete();
                    case 7 -> exportCsv();
                    case 0 -> inMenu = false;
                    default -> System.out.println("  ⚠  Invalid option.");
                }
            } catch (ValidationException e) {
                System.out.println("  ⚠  " + e.getMessage());
            } catch (Exception e) {
                System.out.println("  ✘  Unexpected error: " + e.getMessage());
            }
        }
    }

    // ── OPERATIONS ────────────────────────────────────────────────────────────

    private void listAll() {
        List<Loan> loans = loanService.listAll();
        ConsoleUtils.printHeader("ALL LOANS (" + loans.size() + ")");
        ConsoleUtils.paginate(scanner, loans, PAGE_SIZE);
    }

    private void listOutstanding() {
        List<Loan> loans = loanService.listOutstanding();
        ConsoleUtils.printHeader("OUTSTANDING LOANS (" + loans.size() + ")");
        ConsoleUtils.printList(loans, "all books are returned");
    }

    private void findById() {
        int id  = ConsoleUtils.readInt(scanner, "  Loan ID: ");
        Loan l  = loanService.getById(id);
        System.out.println("  Found: " + l);
    }

    private void checkout() {
        ConsoleUtils.printHeader("CHECKOUT BOOK");
        int bookId        = ConsoleUtils.readInt(scanner, "  Book ID to check out: ");
        String borrower   = ConsoleUtils.readString(scanner, "  Borrower name: ");
        Loan loan         = loanService.checkout(bookId, borrower);
        AuditLogger.created("Loan", loan.getId());
        System.out.println("  ✔  Loan created: " + loan);
        System.out.println("      Book id=" + bookId + " is now marked UNAVAILABLE.");
    }

    private void returnBook() {
        ConsoleUtils.printHeader("RETURN BOOK");
        int loanId = ConsoleUtils.readInt(scanner, "  Loan ID to return: ");
        loanService.returnBook(loanId);
        AuditLogger.updated("Loan(return)", loanId);
        System.out.println("  ✔  Loan id=" + loanId + " returned. Book is now AVAILABLE.");
    }

    private void delete() {
        ConsoleUtils.printHeader("DELETE LOAN");
        int id     = ConsoleUtils.readInt(scanner, "  Loan ID to delete: ");
        Loan loan  = loanService.getById(id);
        System.out.println("  About to delete: " + loan);
        String confirm = ConsoleUtils.readString(scanner, "  Type 'yes' to confirm: ");
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Cancelled.");
            return;
        }
        loanService.delete(id);
        AuditLogger.deleted("Loan", id);
        System.out.println("  ✔  Loan id=" + id + " deleted.");
    }

    private void exportCsv() {
        List<Loan> loans = loanService.listAll();
        backgroundTaskService.exportLoansAsync(loans);
    }
}
