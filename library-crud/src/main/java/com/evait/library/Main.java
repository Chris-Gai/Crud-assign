package com.evait.library;

import com.evait.library.config.AppContext;
import com.evait.library.ui.ConsoleUtils;

import java.util.Scanner;

/*
 * Main — application entry point.
 *
 * This class does exactly two things:
 *   1. Create AppContext (which wires every layer internally).
 *   2. Run the top-level menu loop.
 *
 * Main imports zero DAO classes, zero Service classes, and zero java.sql types.
 * It holds no reference to any concrete implementation.
 * If the entire storage layer were swapped out, this file would not change.
 */
public class Main {

    public static void main(String[] args) {

        Scanner scanner  = new Scanner(System.in);
        AppContext ctx   = new AppContext(scanner); // all wiring happens here

        boolean running = true;
        while (running) {
            ConsoleUtils.printHeader("LIBRARY MANAGEMENT SYSTEM");
            System.out.println("  1. Authors");
            System.out.println("  2. Books");
            System.out.println("  3. Loans");
            System.out.println("  0. Exit");

            int choice = ConsoleUtils.readInt(scanner, "\n  Choose: ");
            try {
                switch (choice) {
                    case 1 -> ctx.getAuthorMenu().show();
                    case 2 -> ctx.getBookMenu().show();
                    case 3 -> ctx.getLoanMenu().show();
                    case 0 -> running = false;
                    default -> System.out.println("  ⚠  Invalid option. Try again.");
                }
            } catch (Exception e) {
                System.out.println("  ✘  Unexpected error: " + e.getMessage());
            }
        }

        ctx.getBackgroundTaskService().shutdown();
        scanner.close();
        System.out.println("\nGoodbye!");
    }
}
