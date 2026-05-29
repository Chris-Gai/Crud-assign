package com.evait.library.service;

import com.evait.library.dao.BookDAO;
import com.evait.library.exception.ValidationException;
import com.evait.library.model.Book;

import java.util.List;

/*
 * BookService — business logic layer for books.
 * Validates input before persisting and enforces rules like:
 *   - ISBN must be at least 10 characters
 *   - authorId must be a positive integer (FK integrity enforced by DB)
 * Uses soft delete by default; hard delete is available for admin use.
 */
public class BookService {

    private final BookDAO bookDAO;
    private final AuthorService authorService; // validates that authorId actually exists

    public BookService(BookDAO bookDAO, AuthorService authorService) {
        this.bookDAO       = bookDAO;
        this.authorService = authorService;
    }

    public Book add(Book book) {
        validate(book);
        authorService.getById(book.getAuthorId()); // throws ValidationException if author missing
        bookDAO.save(book);
        return book;
    }

    public List<Book> listAll() {
        return bookDAO.findAllActive();
    }

    public Book getById(int id) {
        return bookDAO.findById(id)
            .orElseThrow(() -> new ValidationException("No book found with id " + id));
    }

    public List<Book> search(String query) {
        if (query == null || query.isBlank())
            throw new ValidationException("Search query cannot be empty");
        return bookDAO.search(query.trim());
    }

    public List<Book> findByAuthor(int authorId) {
        authorService.getById(authorId); // confirm author exists
        return bookDAO.findByAuthorId(authorId);
    }

    public Book update(int id, String title, String isbn, int authorId) {
        Book existing = getById(id);
        existing.setTitle(title.trim());
        existing.setIsbn(isbn.trim());
        existing.setAuthorId(authorId);
        validate(existing);
        authorService.getById(authorId);
        bookDAO.update(existing);
        return existing;
    }

    // Soft delete — sets deleted_at; record is preserved for reporting
    public void softDelete(int id) {
        getById(id);
        bookDAO.softDeleteById(id);
    }

    // Hard delete — permanently removes the row
    public void hardDelete(int id) {
        getById(id);
        bookDAO.deleteById(id);
    }

    // ── PRIVATE VALIDATION ────────────────────────────────────────────────────

    private void validate(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank())
            throw new ValidationException("Title is required");
        if (book.getIsbn() == null || book.getIsbn().length() < 10)
            throw new ValidationException("ISBN must be at least 10 characters");
        if (book.getAuthorId() <= 0)
            throw new ValidationException("A valid author ID must be provided");
    }
}
