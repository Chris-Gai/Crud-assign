package com.evait.library.ui;

import java.util.List;
import java.util.Scanner;

/*
 * ConsoleUtils — shared input/output helpers used by all menus.
 * Centralizing these here means every menu handles bad input the same way
 * and the Scanner is never duplicated.
 */
public final class ConsoleUtils {

    private ConsoleUtils() {}

    // ── INPUT HELPERS ─────────────────────────────────────────────────────────

    /*
     * readInt — loops until the user types a valid integer.
     * Never throws NumberFormatException out to the caller.
     */
    public static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Please enter a valid number.");
            }
        }
    }

    /*
     * readString — trims whitespace; re-prompts if the result is empty.
     */
    public static String readString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("  ⚠  This field cannot be empty.");
        }
    }

    /*
     * readOptionalString — returns empty string if the user presses Enter,
     * used for optional fields like nationality.
     */
    public static String readOptionalString(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // ── DISPLAY HELPERS ───────────────────────────────────────────────────────

    public static void printSeparator() {
        System.out.println("─".repeat(60));
    }

    public static void printHeader(String title) {
        System.out.println();
        printSeparator();
        System.out.println("  " + title);
        printSeparator();
    }

    public static <T> void printList(List<T> items, String emptyMessage) {
        if (items.isEmpty()) {
            System.out.println("  (no records found — " + emptyMessage + ")");
        } else {
            items.forEach(item -> System.out.println("  " + item));
        }
    }

    /*
     * paginate — prints items PAGE_SIZE at a time and waits for Enter
     * between pages so the user is not flooded by hundreds of rows.
     */
    public static <T> void paginate(Scanner scanner, List<T> items, int pageSize) {
        if (items.isEmpty()) {
            System.out.println("  (no records)");
            return;
        }
        int total = items.size();
        int page  = 0;
        while (page * pageSize < total) {
            int from = page * pageSize;
            int to   = Math.min(from + pageSize, total);
            System.out.printf("  --- Page %d / %d (showing %d–%d of %d) ---%n",
                    page + 1, (int) Math.ceil((double) total / pageSize), from + 1, to, total);
            items.subList(from, to).forEach(item -> System.out.println("  " + item));
            if (to < total) {
                System.out.print("  [Enter] next page, [q] quit listing: ");
                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("q")) break;
            }
            page++;
        }
    }
}
