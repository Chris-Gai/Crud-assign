package com.evait.library.ui;

import com.evait.library.exception.ValidationException;
import com.evait.library.model.Author;
import com.evait.library.service.AuthorService;
import com.evait.library.util.AuditLogger;

import java.util.List;
import java.util.Scanner;

/*
 * AuthorMenu — console UI for all Author CRUD operations.
 * This class contains zero SQL and zero business logic.
 * It reads user input, calls AuthorService, and prints results.
 */
public class AuthorMenu {

    private static final int PAGE_SIZE = 10;

    private final AuthorService authorService;
    private final Scanner scanner;

    public AuthorMenu(AuthorService authorService, Scanner scanner) {
        this.authorService = authorService;
        this.scanner       = scanner;
    }

    public void show() {
        boolean inMenu = true;
        while (inMenu) {
            ConsoleUtils.printHeader("AUTHORS");
            System.out.println("  1. List all authors");
            System.out.println("  2. Find author by ID");
            System.out.println("  3. Search by name");
            System.out.println("  4. Add author");
            System.out.println("  5. Update author");
            System.out.println("  6. Delete author");
            System.out.println("  0. Back to main menu");

            int choice = ConsoleUtils.readInt(scanner, "\n  Choose: ");
            try {
                switch (choice) {
                    case 1 -> listAll();
                    case 2 -> findById();
                    case 3 -> search();
                    case 4 -> add();
                    case 5 -> update();
                    case 6 -> delete();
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

    // ── OPERATIONS ─────────────────────────────────────────────────────────

    private void listAll() {
        List<Author> authors = authorService.listAll();
        ConsoleUtils.printHeader("ALL AUTHORS (" + authors.size() + ")");
        ConsoleUtils.paginate(scanner, authors, PAGE_SIZE);
    }

    private void findById() {
        int id = ConsoleUtils.readInt(scanner, "  Author ID: ");
        Author a = authorService.getById(id);
        System.out.println("  Found: " + a);
    }

    private void search() {
        String term = ConsoleUtils.readString(scanner, "  Search name: ");
        List<Author> results = authorService.search(term);
        ConsoleUtils.printHeader("SEARCH RESULTS (" + results.size() + ")");
        ConsoleUtils.printList(results, "no matches for '" + term + "'");
    }

    private void add() {
        ConsoleUtils.printHeader("ADD AUTHOR");
        String name        = ConsoleUtils.readString(scanner, "  Name: ");
        String nationality = ConsoleUtils.readOptionalString(scanner, "  Nationality (optional): ");
        Author author = new Author(name, nationality.isEmpty() ? null : nationality);
        authorService.add(author);
        AuditLogger.created("Author", author.getId());
        System.out.println("  ✔  Saved: " + author);
    }

    private void update() {
        ConsoleUtils.printHeader("UPDATE AUTHOR");
        int id             = ConsoleUtils.readInt(scanner, "  Author ID to update: ");
        Author existing    = authorService.getById(id);
        System.out.println("  Current: " + existing);
        String name        = ConsoleUtils.readString(scanner, "  New name: ");
        String nationality = ConsoleUtils.readOptionalString(scanner, "  New nationality (blank to clear): ");
        Author updated     = authorService.update(id, name, nationality);
        AuditLogger.updated("Author", id);
        System.out.println("  ✔  Updated: " + updated);
    }

    private void delete() {
        ConsoleUtils.printHeader("DELETE AUTHOR");
        int id          = ConsoleUtils.readInt(scanner, "  Author ID to delete: ");
        Author existing = authorService.getById(id);
        System.out.println("  About to delete: " + existing);
        String confirm  = ConsoleUtils.readString(scanner, "  Type 'yes' to confirm: ");
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Cancelled.");
            return;
        }
        authorService.delete(id);
        AuditLogger.deleted("Author", id);
        System.out.println("  ✔  Author id=" + id + " deleted.");
    }
}
