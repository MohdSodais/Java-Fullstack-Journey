package Days;

import java.util.Scanner;

public class Day66 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for locker banks and max days before escalation to office
        String[] banks = {"Lobby Small", "Lobby Medium", "Garage Large"};
        int[] maxDwellDays = {3, 4, 2};

        // 2D Arrays: rows = banks (3), columns = compartments (4)
        String[][] trackingIds = {
                {"PKG-11", null,     "PKG-19", null},
                {null,     "PKG-24", null,     "PKG-28"},
                {"PKG-31", null,     null,     null}
        };
        int[][] daysHeld = {
                {3, 0, 1, 0},
                {0, 2, 0, 4},
                {2, 0, 0, 0}
        };

        boolean running = true;
        System.out.println("=== APARTMENT MAILROOM PARCEL LOCKER MATRIX ===");

        while (running) {
            printGrid(banks, maxDwellDays, trackingIds, daysHeld);

            System.out.println("\n1. Drop Off Parcel  \n2. Pick Up Parcel  \n3. Advance Day (+1d)  \n4. Exit");
            System.out.print("Choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                System.out.print("Bank (1-3) and Locker (1-4): ");
                int b = scanner.nextInt() - 1;
                int c = scanner.nextInt() - 1;
                scanner.nextLine();

                if (!inBounds(b, c, trackingIds)) {
                    System.out.println("Out of range.");
                } else if (trackingIds[b][c] != null) {
                    System.out.println("Locker already holds " + trackingIds[b][c] + ".");
                } else {
                    System.out.print("Tracking code (e.g., PKG-42): ");
                    String code = scanner.nextLine().trim().toUpperCase();
                    if (code.isEmpty()) {
                        System.out.println("Tracking code cannot be blank.");
                    } else {
                        trackingIds[b][c] = code;
                        daysHeld[b][c] = 0;
                        System.out.printf("Stored %s in %s, Locker %d.\n", code, banks[b], (c + 1));
                    }
                }

            } else if (choice == 2) {
                System.out.print("Bank (1-3) and Locker (1-4): ");
                int b = scanner.nextInt() - 1;
                int c = scanner.nextInt() - 1;

                if (!inBounds(b, c, trackingIds) || trackingIds[b][c] == null) {
                    System.out.println("Locker is already empty.");
                } else {
                    String pickedUp = trackingIds[b][c];
                    trackingIds[b][c] = null;
                    daysHeld[b][c] = 0;
                    System.out.printf("Released %s from %s, Locker %d.\n", pickedUp, banks[b], (c + 1));
                }

            } else if (choice == 3) {
                int overdue = 0;
                for (int b = 0; b < trackingIds.length; b++) {
                    for (int c = 0; c < trackingIds[b].length; c++) {
                        if (trackingIds[b][c] != null) {
                            daysHeld[b][c]++;
                            if (daysHeld[b][c] > maxDwellDays[b]) {
                                overdue++;
                            }
                        }
                    }
                }
                System.out.printf("Advanced 1 day (%d overdue parcel(s) past dwell limit).\n", overdue);

            } else if (choice == 4) {
                running = false;
            } else {
                System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }

    static boolean inBounds(int b, int c, String[][] grid) {
        return b >= 0 && b < grid.length && c >= 0 && c < grid[b].length;
    }
4

    static void printGrid(String[] banks, int[] maxDays, String[][] ids, int[][] days) {
        System.out.println("\nBank (Limit)        | L1         | L2         | L3         | L4");
        System.out.println("--------------------+------------+------------+------------+------------");
        int openCount = 0;
        int overdueCount = 0;

        for (int b = 0; b < banks.length; b++) {
            System.out.printf("%-19s | ", banks[b] + " " + maxDays[b] + "d");
            for (int c = 0; c < ids[b].length; c++) {
                String cell;
                if (ids[b][c] == null) {
                    cell = "[OPEN]";
                    openCount++;
                } else {
                    boolean late = days[b][c] > maxDays[b];
                    if (late) overdueCount++;
                    cell = String.format("%s %dd%s", ids[b][c], days[b][c], late ? "!" : "");
                }
                System.out.printf("%-10s | ", cell);
            }
            System.out.println();
        }
        System.out.printf("! = Overdue | Open lockers: %d | Overdue parcels: %d\n", openCount, overdueCount);
    }
}