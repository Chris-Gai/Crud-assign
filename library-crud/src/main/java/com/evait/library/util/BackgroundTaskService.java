package com.evait.library.util;

import com.evait.library.model.Book;
import com.evait.library.model.Loan;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/*
 * BackgroundTaskService — manages all background thread operations.
 *
 * Uses a ScheduledExecutorService (never raw Thread.start()) to:
 *   1. Run CSV exports on a background thread so the menu stays responsive.
 *   2. Schedule an auto-backup every 5 minutes.
 *
 * shutdown() must be called when the application exits so threads
 * are not left running after main() returns.
 */
public class BackgroundTaskService {

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final ScheduledExecutorService executor =
            Executors.newScheduledThreadPool(2);

    private final CsvExporter csvExporter = new CsvExporter();

    // ── BACKGROUND EXPORT ─────────────────────────────────────────────────────

    public void exportBooksAsync(List<Book> books) {
        String filename = "exports/books_" + LocalDateTime.now().format(STAMP) + ".csv";
        Path target = Paths.get(filename);
        System.out.println("[Background] Book export queued → " + filename);
        executor.submit(() -> {
            try {
                csvExporter.exportBooks(books, target);
                System.out.println("\n[Background] ✔ Book export complete: " + target.toAbsolutePath());
            } catch (Exception e) {
                System.err.println("\n[Background] ✘ Book export failed: " + e.getMessage());
            }
        });
    }

    public void exportLoansAsync(List<Loan> loans) {
        String filename = "exports/loans_" + LocalDateTime.now().format(STAMP) + ".csv";
        Path target = Paths.get(filename);
        System.out.println("[Background] Loan export queued → " + filename);
        executor.submit(() -> {
            try {
                csvExporter.exportLoans(loans, target);
                System.out.println("\n[Background] ✔ Loan export complete: " + target.toAbsolutePath());
            } catch (Exception e) {
                System.err.println("\n[Background] ✘ Loan export failed: " + e.getMessage());
            }
        });
    }

    // ── SCHEDULED AUTO-BACKUP ─────────────────────────────────────────────────

    /*
     * Schedules a periodic book backup every intervalMinutes minutes.
     * The bookSupplier lambda is called at backup time so the data is fresh.
     */
    public void scheduleBookBackup(java.util.function.Supplier<List<Book>> bookSupplier,
                                   long intervalMinutes) {
        executor.scheduleAtFixedRate(() -> {
            try {
                List<Book> books = bookSupplier.get();
                String filename  = "exports/backup_books_" + LocalDateTime.now().format(STAMP) + ".csv";
                csvExporter.exportBooks(books, Paths.get(filename));
                System.out.println("\n[AutoBackup] ✔ Books backed up to " + filename);
            } catch (Exception e) {
                System.err.println("\n[AutoBackup] ✘ Backup failed: " + e.getMessage());
            }
        }, intervalMinutes, intervalMinutes, TimeUnit.MINUTES);
        System.out.println("[AutoBackup] Scheduled every " + intervalMinutes + " minute(s).");
    }

    // ── SHUTDOWN ─────────────────────────────────────────────────────────────

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
