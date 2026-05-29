package com.evait.library.ui;

import com.evait.library.exception.ValidationException;
import com.evait.library.model.Book;
import com.evait.library.service.BookService;
import com.evait.library.util.AuditLogger;
import com.evait.library.util.BackgroundTaskService;

import java.util.List;
import java.util.Scanner;

/*
 * BookMenu — console UI for all Book CRUD operations.
 * Exports are dispatched to BackgroundTaskService so the menu never freezes
 * while a large CSV is being written.
 */
public class BookMenu {

    private static final int PAGE_SIZE = 10;

    private final BookService bookService;
    private final BackgroundTaskService backgroundTaskService;
    private final Scanner scanner;

    public BookMenu(BookService bookService, BackgroundTaskService backgroundTaskService,
                    Scanner scanner) {
        this.bookService           = bookService;
        this.backgroundTaskService = backgroundTaskService;
        this.scanner               = scanner;
    }

    public void show() {
        boolean inMenu = true;
        while (inMenu) {
            ConsoleUtils.printHeader("BOOKS");
            System.out.println("  1. List all books");
            System.out.println("  2. Find book by ID");
            System.out.println("  3. Search by title or ISBN");
            System.out.println("  4. Add book");
            System.out.println("  5. Update book");
            System.out.println("  6. Soft-delete book (preserve record)");
            System.out.println("  7. Export books to CSV (background)");
            System.out.println("  0. Back to main menu");

            int choice = ConsoleUtils.readInt(scanner, "\n  Choose: ");
            try {
                switch (choice) {
                    case 1 -> listAll();
                    case 2 -> findById();
                    case 3 -> search();
                    case 4 -> add();
                    case 5 -> update();
                    case 6 -> softDelete();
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
        List<Book> books = bookService.listAll();
        ConsoleUtils.printHeader("ALL ACTIVE BOOKS (" + books.size() + ")");
        ConsoleUtils.paginate(scanner, books, PAGE_SIZE);
    }

    private void findById() {
        int id = ConsoleUtils.readInt(scanner, "  Book ID: ");
        Book b = bookService.getById(id);
        System.out.println("  Found: " + b);
    }

    private void search() {
        String query    = ConsoleUtils.readString(scanner, "  Search title or ISBN: ");
        List<Book> hits = bookService.search(query);
        ConsoleUtils.printHeader("SEARCH RESULTS (" + hits.size() + ")");
        ConsoleUtils.printList(hits, "no matches for '" + query + "'");
    }

    private void add() {
        ConsoleUtils.printHeader("ADD BOOK");
        String title = ConsoleUtils.readString(scanner, "  Title: ");
        String isbn  = ConsoleUtils.readString(scanner, "  ISBN (min 10 chars): ");
        int authorId = ConsoleUtils.readInt(scanner, "  Author ID: ");
        Book book    = new Book(title, isbn, authorId, true);
        bookService.add(book);
        AuditLogger.created("Book", book.getId());
        System.out.println("  ✔  Saved: " + book);
    }

    private void update() {
        ConsoleUtils.printHeader("UPDATE BOOK");
        int id       = ConsoleUtils.readInt(scanner, "  Book ID to update: ");
        Book current = bookService.getById(id);
        System.out.println("  Current: " + current);
        String title = ConsoleUtils.readString(scanner, "  New title: ");
        String isbn  = ConsoleUtils.readString(scanner, "  New ISBN: ");
        int authorId = ConsoleUtils.readInt(scanner, "  New Author ID: ");
        Book updated = bookService.update(id, title, isbn, authorId);
        AuditLogger.updated("Book", id);
        System.out.println("  ✔  Updated: " + updated);
    }

    private void softDelete() {
        ConsoleUtils.printHeader("SOFT-DELETE BOOK");
        int id       = ConsoleUtils.readInt(scanner, "  Book ID to soft-delete: ");
        Book current = bookService.getById(id);
        System.out.println("  About to soft-delete (record preserved): " + current);
        String confirm = ConsoleUtils.readString(scanner, "  Type 'yes' to confirm: ");
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Cancelled.");
            return;
        }
        bookService.softDelete(id);
        AuditLogger.deleted("Book(soft)", id);
        System.out.println("  ✔  Book id=" + id + " soft-deleted.");
    }

    private void exportCsv() {
        List<Book> books = bookService.listAll();
        backgroundTaskService.exportBooksAsync(books);
        // Returns immediately — export runs on background thread
    }
}
