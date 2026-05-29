package com.evait.library.dao.impl;

import com.evait.library.config.DBUtil;
import com.evait.library.dao.BookDAO;
import com.evait.library.exception.DataAccessException;
import com.evait.library.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/*
 * BookDAOImpl — MySQL-backed implementation of BookDAO.
 * Soft deletes are implemented via the deleted_at column:
 *   - softDeleteById() sets deleted_at = NOW()
 *   - findAllActive() and search() filter WHERE deleted_at IS NULL
 *   - findAll() returns everything including soft-deleted rows (admin view)
 *
 * setAvailability() accepts an external Connection so the LoanService
 * can include this update inside a transaction without crossing layer boundaries.
 */
public class BookDAOImpl implements BookDAO {

    // ── CREATE ────────────────────────────────────────────────────────────────

    @Override
    public void save(Book book) {
        String sql = "INSERT INTO books (title, isbn, author_id, available) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getIsbn());
            ps.setInt(3, book.getAuthorId());
            ps.setBoolean(4, book.isAvailable());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) book.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to save book", e);
        }
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    @Override
    public Optional<Book> findById(int id) {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find book id=" + id, e);
        }
    }

    @Override
    public List<Book> findAll() {
        return queryBooks("SELECT * FROM books ORDER BY id", null);
    }

    @Override
    public List<Book> findAllActive() {
        return queryBooks("SELECT * FROM books WHERE deleted_at IS NULL ORDER BY title", null);
    }

    @Override
    public List<Book> findByAuthorId(int authorId) {
        List<Book> results = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE author_id = ? AND deleted_at IS NULL ORDER BY title";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find books for author id=" + authorId, e);
        }
        return results;
    }

    @Override
    public List<Book> search(String query) {
        List<Book> results = new ArrayList<>();
        // Search by title OR isbn using LIKE — both parameterized safely
        String sql = "SELECT * FROM books WHERE deleted_at IS NULL " +
                     "AND (title LIKE ? OR isbn LIKE ?) ORDER BY title";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + query + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search books", e);
        }
        return results;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    @Override
    public void update(Book book) {
        String sql = "UPDATE books SET title = ?, isbn = ?, author_id = ?, available = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getIsbn());
            ps.setInt(3, book.getAuthorId());
            ps.setBoolean(4, book.isAvailable());
            ps.setInt(5, book.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update book id=" + book.getId(), e);
        }
    }

    /*
     * setAvailability — accepts a caller-managed Connection so LoanService
     * can include this in an atomic transaction without touching java.sql directly.
     */
    @Override
    public void setAvailability(int bookId, boolean available, Connection conn) throws SQLException {
        String sql = "UPDATE books SET available = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    @Override
    public void softDeleteById(int id) {
        String sql = "UPDATE books SET deleted_at = NOW() WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to soft-delete book id=" + id, e);
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to hard-delete book id=" + id, e);
        }
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private List<Book> queryBooks(String sql, Object unused) {
        List<Book> results = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) results.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Failed to query books", e);
        }
        return results;
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setTitle(rs.getString("title"));
        b.setIsbn(rs.getString("isbn"));
        b.setAuthorId(rs.getInt("author_id"));
        b.setAvailable(rs.getBoolean("available"));
        b.setDeletedAt(rs.getString("deleted_at"));
        return b;
    }
}
