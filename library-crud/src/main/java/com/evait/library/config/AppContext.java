package com.evait.library.config;

import com.evait.library.dao.impl.AuthorDAOImpl;
import com.evait.library.dao.impl.BookDAOImpl;
import com.evait.library.dao.impl.LoanDAOImpl;
import com.evait.library.service.AuthorService;
import com.evait.library.service.BookService;
import com.evait.library.service.LoanService;
import com.evait.library.ui.AuthorMenu;
import com.evait.library.ui.BookMenu;
import com.evait.library.ui.LoanMenu;
import com.evait.library.util.BackgroundTaskService;

import java.util.Scanner;

/*
 * AppContext — constructs and wires every layer of the application.
 *
 * This is the only class in the codebase that imports DAO impl classes.
 * Main never knows which DAO implementation is in use — it just asks
 * AppContext for the menus it needs. Swapping MySQL for any other storage
 * means changing the three lines inside this class and nothing else.
 *
 * This is manual dependency injection: no Spring, no framework.
 * The pattern is identical in principle to how a DI container works —
 * one place builds the object graph, everything else receives interfaces.
 */
public class AppContext {

    private final BackgroundTaskService backgroundTaskService;
    private final AuthorMenu authorMenu;
    private final BookMenu   bookMenu;
    private final LoanMenu   loanMenu;

    public AppContext(Scanner scanner) {

        // ── Persistence layer (impl details stay here) ────────────────────
        AuthorDAOImpl authorDAO = new AuthorDAOImpl();
        BookDAOImpl   bookDAO   = new BookDAOImpl();
        LoanDAOImpl   loanDAO   = new LoanDAOImpl();

        // ── Infrastructure ────────────────────────────────────────────────
        TransactionManager txManager = new TransactionManager();

        // ── Service layer (receives interfaces) ───────────────────────────
        AuthorService authorService = new AuthorService(authorDAO);
        BookService   bookService   = new BookService(bookDAO, authorService);
        LoanService   loanService   = new LoanService(loanDAO, bookDAO, bookService, txManager);

        // ── Background tasks ──────────────────────────────────────────────
        this.backgroundTaskService = new BackgroundTaskService();
        backgroundTaskService.scheduleBookBackup(bookService::listAll, 5);

        // ── UI layer ──────────────────────────────────────────────────────
        this.authorMenu = new AuthorMenu(authorService, scanner);
        this.bookMenu   = new BookMenu(bookService, backgroundTaskService, scanner);
        this.loanMenu   = new LoanMenu(loanService, backgroundTaskService, scanner);
    }

    public AuthorMenu           getAuthorMenu()  { return authorMenu; }
    public BookMenu             getBookMenu()    { return bookMenu; }
    public LoanMenu             getLoanMenu()    { return loanMenu; }
    public BackgroundTaskService getBackgroundTaskService() { return backgroundTaskService; }
}
