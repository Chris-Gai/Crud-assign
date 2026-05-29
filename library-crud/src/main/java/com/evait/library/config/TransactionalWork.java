package com.evait.library.config;

import java.sql.Connection;
import java.sql.SQLException;

/*
 * TransactionalWork — a single-method interface (functional interface)
 * that represents a unit of work to run inside a transaction.
 *
 * The lambda receives a Connection that is already in autoCommit=false mode.
 * It must NOT call commit() or rollback() — TransactionManager owns that.
 * It must NOT close the connection — TransactionManager owns that too.
 *
 * This is the only place java.sql leaks across a layer boundary, and it
 * lives in the config package deliberately: it is infrastructure, not
 * business logic. Services import this interface but never import Connection
 * or SQLException directly.
 */
@FunctionalInterface
public interface TransactionalWork {
    void execute(Connection conn) throws SQLException;
}
