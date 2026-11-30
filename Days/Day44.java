package Days;

import java.util.Scanner;

public class Day44 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String[] habits = {
                "Drink 2L Water",
                "Read 20 Pages",
                "30-Min Workout",
                "Code in Java",
                "Sleep Before 11 PM"
        };
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

        // 2D Array: rows = habits (5), columns = days of the week (7)
        boolean[][] log = new boolean[habits.length][days.length];

        // Pre-populate a few sample check-ins
        log[0][0] = true; log[0][1] = true; log[0][2] = true; // 3-day water streak
        log[3][0] = true; log[3][2] = true; log[3][3] = true; // Coding check-ins

        boolean running = true;
        System.out.println("=== WEEKLY HABIT & STREAK TRACKER ===");

        while (running) {
            printTrackerGrid(habits, days, log);

            System.out.println("\n1. Toggle Habit Completion (Check / Uncheck)");
            System.out.println("2. View Daily & Habit Completion Analytics");
            System.out.println("3. Reset Entire Week");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Enter Habit Number (1-" + habits.length + "): ");
                int habitIdx = scanner.nextInt() - 1;
                System.out.print("Enter Day Number (1=Mon ... 7=Sun): ");
                int dayIdx = scanner.nextInt() - 1;

                if (habitIdx >= 0 && habitIdx < habits.length && dayIdx >= 0 && dayIdx < days.length) {
                    // Flip boolean state using logical NOT (!)
                    log[habitIdx][dayIdx] = !log[habitIdx][dayIdx];
                    String state = log[habitIdx][dayIdx] ? "COMPLETED " : "UNMARKED ⬜";
                    System.out.println("Updated '" + habits[habitIdx] + "' on " + days[dayIdx] + " -> " + state);
                } else {
                    System.out.println(" Invalid habit or day number.");
                }

            } else if (choice == 2) {
                printAnalytics(habits, days, log);

            } else if (choice == 3) {
                for (int r = 0; r < habits.length; r++) {
                    for (int c = 0; c < days.length; c++) {
                        log[r][c] = false;
                    }
                }
                System.out.println(" All weekly check-ins cleared for a fresh week.");

            } else if (choice == 4) {
                System.out.println("Closing Habit Tracker. Keep building those streaks!");
                running = false;
            } else {
                System.out.println(" Invalid option. Choose between 1 and 4.");
            }
        }

        scanner.close();
    }

    // Renders the 2D habit grid along with each habit's longest consecutive streak
    public static void printTrackerGrid(String[] habits, String[] days, boolean[][] log) {
        System.out.println("\n-------------------------------------------------------------------------");
        System.out.print("ID | Habit               | ");
        for (String day : days) {
            System.out.printf("%-4s", day);
        }
        System.out.println("| Best Streak");
        System.out.println("-------------------------------------------------------------------------");

        for (int r = 0; r < habits.length; r++) {
            System.out.printf("%-2d | %-19s | ", (r + 1), habits[r]);
            for (int c = 0; c < days.length; c++) {
                System.out.print(log[r][c] ? "[X] " : "[ ] ");
            }
            int bestStreak = calculateLongestStreak(log[r]);
            System.out.println("| " + bestStreak + " day(s)");
        }
        System.out.println("-------------------------------------------------------------------------");
    }

    // Scans a single 1D boolean row to find the longest run of consecutive true values
    public static int calculateLongestStreak(boolean[] weekRow) {
        int maxStreak = 0;
        int currentStreak = 0;

        for (boolean completed : weekRow) {
            if (completed) {
                currentStreak++;
                if (currentStreak > maxStreak) {
                    maxStreak = currentStreak;
                }
            } else {
                currentStreak = 0;
            }
        }
        return maxStreak;
    }

    // Computes both row-wise (per habit) and column-wise (per day) completion rates
    public static void printAnalytics(String[] habits, String[] days, boolean[][] log) {
        System.out.println("\n=== WEEKLY COMPLETION ANALYTICS ===");

        // 1. Per-Habit Completion (Row-wise sums)
        System.out.println("\n--- By Habit ---");
        for (int r = 0; r < habits.length; r++) {
            int count = 0;
            for (int c = 0; c < days.length; c++) {
                if (log[r][c]) count++;
            }
            double pct = (count * 100.0) / days.length;
            System.out.printf("%-20s: %d/%d days (%.1f%%)\n", habits[r], count, days.length, pct);
        }

        // 2. Per-Day Productivity (Column-wise sums)
        System.out.println("\n--- By Day of Week ---");
        int bestDayIdx = 0;
        int bestDayCount = -1;

        for (int c = 0; c < days.length; c++) {
            int dayTotal = 0;
            for (int r = 0; r < habits.length; r++) {
                if (log[r][c]) dayTotal++;
            }
            if (dayTotal > bestDayCount) {
                bestDayCount = dayTotal;
                bestDayIdx = c;
            }
            double pct = (dayTotal * 100.0) / habits.length;
            System.out.printf("%-4s: %d/%d habits (%.1f%%)\n", days[c], dayTotal, habits.length, pct);
        }

        System.out.println("\n Most Productive Day: " + days[bestDayIdx] + " (" + bestDayCount + "/" + habits.length + " habits completed)");
    }
}
