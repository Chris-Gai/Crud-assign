package com.evait.library.dao;

import com.evait.library.model.Book;

import java.util.List;
import java.util.Optional;

/*
 * BookDAO — defines persistence operations for the Book entity.
 * findAllActive() excludes soft-deleted rows (deleted_at IS NULL).
 * search() supports LIKE queries for title or ISBN.
 */
public interface BookDAO {
    void save(Book book);
    Optional<Book> findById(int id);
    List<Book> findAll();
    List<Book> findAllActive();
    List<Book> findByAuthorId(int authorId);
    List<Book> search(String query);
    void update(Book book);
    void softDeleteById(int id);
    void deleteById(int id);
    void setAvailability(int bookId, boolean available, java.sql.Connection conn) throws java.sql.SQLException;
}
