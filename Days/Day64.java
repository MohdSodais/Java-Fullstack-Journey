package Days;

import java.util.Scanner;

public class Day64 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for dorm laundry rooms and default wash cycle durations (minutes)
        String[] rooms = {"North Hall", "South Hall", "Annex Wing"};
        int[] defaultCycleMin = {40, 35, 45};

        int washersPerRoom = 4;

        // 2D Array: rows = rooms (3), columns = washers (4)
        // 0 = Open, >0 = Active cycle minutes left, -1 = Out of Order
        int[][] timers = {
                {32, 0, 14, 0},
                {0, -1, 28, 8},
                {19, 0, 0, 35}
        };

        boolean running = true;
        System.out.println("=== DORM LAUNDRY WASHER & CYCLE TIMER MATRIX ===");

        while (running) {
            printGrid(rooms, defaultCycleMin, timers);

            System.out.println("\n1. Start Washer  \n2. Advance Clock (+N min)  \n3. Clear/Finish  \n4. Toggle Out-of-Order  \n5. Exit");
            System.out.print("Choice: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Room (1-3) and Washer (1-4): ");
                int r = scanner.nextInt() - 1;
                int w = scanner.nextInt() - 1;

                if (!inBounds(r, w, timers)) {
                    System.out.println("Out of range.");
                } else if (timers[r][w] != 0) {
                    System.out.println("Washer is busy or out of order.");
                } else {
                    timers[r][w] = defaultCycleMin[r];
                    System.out.printf("Started %s Washer %d (%d min cycle).\n",
                            rooms[r], (w + 1), defaultCycleMin[r]);
                }

            } else if (choice == 2) {
                System.out.print("Minutes to advance: ");
                int step = scanner.nextInt();
                if (step <= 0) {
                    System.out.println("Step must be positive.");
                    continue;
                }

                int finished = 0;
                for (int r = 0; r < timers.length; r++) {
                    for (int w = 0; w < timers[r].length; w++) {
                        if (timers[r][w] > 0) {
                            timers[r][w] = Math.max(0, timers[r][w] - step);
                            if (timers[r][w] == 0) {
                                finished++;
                                System.out.printf("DONE: %s Washer %d cycle complete!\n", rooms[r], (w + 1));
                            }
                        }
                    }
                }
                System.out.printf("Advanced %d min (%d cycle(s) finished).\n", step, finished);

            } else if (choice == 3) {
                System.out.print("Room (1-3) and Washer (1-4): ");
                int r = scanner.nextInt() - 1;
                int w = scanner.nextInt() - 1;

                if (!inBounds(r, w, timers) || timers[r][w] == -1) {
                    System.out.println("Invalid washer or out of order.");
                } else {
                    timers[r][w] = 0;
                    System.out.printf("Marked %s Washer %d as open.\n", rooms[r], (w + 1));
                }

            } else if (choice == 4) {
                System.out.print("Room (1-3) and Washer (1-4): ");
                int r = scanner.nextInt() - 1;
                int w = scanner.nextInt() - 1;

                if (!inBounds(r, w, timers)) {
                    System.out.println("Out of range.");
                } else {
                    timers[r][w] = (timers[r][w] == -1) ? 0 : -1;
                    System.out.printf("Toggled %s Washer %d to %s.\n",
                            rooms[r], (w + 1), (timers[r][w] == -1 ? "OUT OF ORDER" : "OPEN"));
                }

            } else if (choice == 5) {
                running = false;
            } else {
                System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }

    static boolean inBounds(int r, int w, int[][] grid) {
        return r >= 0 && r < grid.length && w >= 0 && w < grid[r].length;
    }

    static void printGrid(String[] rooms, int[] cycles, int[][] timers) {
        System.out.println("\nRoom (Def)     | W1     | W2     | W3     | W4");
        System.out.println("---------------+--------+--------+--------+-------");
        int openCount = 0;

        for (int r = 0; r < rooms.length; r++) {
            System.out.printf("%-14s | ", rooms[r] + " " + cycles[r] + "m");
            for (int w = 0; w < timers[r].length; w++) {
                String tag;
                if (timers[r][w] == -1) {
                    tag = "OOO";
                } else if (timers[r][w] == 0) {
                    tag = "OPEN";
                    openCount++;
                } else {
                    tag = timers[r][w] + "m";
                }
                System.out.printf("%-6s | ", tag);
            }
            System.out.println();
        }
        System.out.println("Open washers: " + openCount);
    }
}
