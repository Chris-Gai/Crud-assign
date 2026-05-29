package com.evait.library.dao.impl;

import com.evait.library.config.DBUtil;
import com.evait.library.dao.LoanDAO;
import com.evait.library.exception.DataAccessException;
import com.evait.library.model.Loan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/*
 * LoanDAOImpl — MySQL-backed implementation of LoanDAO.
 *
 * save() and returnLoan() accept an external Connection rather than
 * creating their own. This lets LoanService coordinate them in a single
 * transaction alongside the book availability update — both operations
 * succeed or both roll back. The DAO never calls commit/rollback itself;
 * that is the Service's responsibility.
 */
public class LoanDAOImpl implements LoanDAO {

    // ── CREATE (transaction-aware) ─────────────────────────────────────────

    @Override
    public void save(Loan loan, Connection conn) throws SQLException {
        String sql = "INSERT INTO loans (book_id, borrower_name, loan_date) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getBookId());
            ps.setString(2, loan.getBorrowerName());
            ps.setDate(3, Date.valueOf(loan.getLoanDate()));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) loan.setId(keys.getInt(1));
            }
        }
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    @Override
    public Optional<Loan> findById(int id) {
        String sql = "SELECT * FROM loans WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find loan id=" + id, e);
        }
    }

    @Override
    public List<Loan> findAll() {
        List<Loan> results = new ArrayList<>();
        String sql = "SELECT * FROM loans ORDER BY loan_date DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) results.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Failed to list loans", e);
        }
        return results;
    }

    @Override
    public List<Loan> findByBookId(int bookId) {
        List<Loan> results = new ArrayList<>();
        String sql = "SELECT * FROM loans WHERE book_id = ? ORDER BY loan_date DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find loans for book id=" + bookId, e);
        }
        return results;
    }

    @Override
    public List<Loan> findOutstanding() {
        List<Loan> results = new ArrayList<>();
        String sql = "SELECT * FROM loans WHERE return_date IS NULL ORDER BY loan_date";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) results.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find outstanding loans", e);
        }
        return results;
    }

    // ── UPDATE (transaction-aware) ────────────────────────────────────────

    @Override
    public void returnLoan(int loanId, Connection conn) throws SQLException {
        String sql = "UPDATE loans SET return_date = CURDATE() WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            ps.executeUpdate();
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM loans WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete loan id=" + id, e);
        }
    }

    // ── ROW MAPPER ────────────────────────────────────────────────────────────

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setId(rs.getInt("id"));
        l.setBookId(rs.getInt("book_id"));
        l.setBorrowerName(rs.getString("borrower_name"));
        l.setLoanDate(rs.getDate("loan_date").toLocalDate());
        Date rd = rs.getDate("return_date");
        if (rd != null) l.setReturnDate(rd.toLocalDate());
        return l;
    }
}
