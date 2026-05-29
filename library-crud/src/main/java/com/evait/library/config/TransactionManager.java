package com.evait.library.config;

import com.evait.library.exception.DataAccessException;

import java.sql.Connection;
import java.sql.SQLException;

/*
 * TransactionManager — opens a connection, wraps the caller's work in a
 * transaction, and commits or rolls back when done.
 *
 * The Service layer never imports java.sql.Connection or java.sql.SQLException.
 * It only imports TransactionalWork (this package) and calls execute() here.
 * All JDBC transaction plumbing is contained in this single class.
 *
 * Usage from a Service:
 *
 *   transactionManager.execute(conn -> {
 *       loanDAO.save(loan, conn);
 *       bookDAO.setAvailability(bookId, false, conn);
 *   });
 */
public class TransactionManager {

    public void execute(TransactionalWork work) {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                work.execute(conn);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new DataAccessException("Transaction failed and was rolled back", e);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not open connection for transaction", e);
        }
    }
}
