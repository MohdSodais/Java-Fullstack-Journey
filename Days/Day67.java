package Days;

import java.util.Scanner;

public class Day67 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for café zones, hourly rate (₹/hr), and collected revenue
        String[] zones = {"Main Floor", "Pro Bootcamp", "VIP Lounge"};
        double[] ratePerHour = {120.0, 200.0, 320.0};
        double[] revenueInr = {1440.0, 2200.0, 1920.0};

        // 2D Array: rows = zones (3), columns = PC stations (4)
        // 0 = Free, >0 = Remaining minutes in active session, -1 = Hardware Maint
        int[][] stationMin = {
                {45, 0, 90, 15},
                {60, 120, 0, -1},
                {30, 0, 75, 0}
        };

        boolean running = true;
        System.out.println("=== PC GAMING CAFE STATION & BILLING MATRIX ===");

        while (running) {
            printGrid(zones, ratePerHour, revenueInr, stationMin);

            System.out.println("\n1. Start/Extend Session  \n2. Tick Clock (-N min)  \n3. End Session  \n4. Toggle Maint  \n5. Exit");
            System.out.print("Choice: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Zone (1-3) and PC (1-4): ");
                int z = scanner.nextInt() - 1;
                int pc = scanner.nextInt() - 1;

                if (!inBounds(z, pc, stationMin)) {
                    System.out.println("Out of range.");
                    continue;
                }
                if (stationMin[z][pc] == -1) {
                    System.out.println("PC is under maintenance.");
                    continue;
                }

                System.out.print("Minutes to add (30, 60, 120): ");
                int mins = scanner.nextInt();
                if (mins <= 0 || mins > 600) {
                    System.out.println("Invalid duration.");
                    continue;
                }

                double charge = (mins / 60.0) * ratePerHour[z];
                stationMin[z][pc] += mins;
                revenueInr[z] += charge;
                System.out.printf("🎮 Added %d min to %s PC %d (Charged ₹%.2f).\n",
                        mins, zones[z], (pc + 1), charge);

            } else if (choice == 2) {
                System.out.print("Minutes to advance: ");
                int step = scanner.nextInt();
                if (step <= 0) {
                    System.out.println("Step must be positive.");
                    continue;
                }

                int finished = 0;
                for (int z = 0; z < stationMin.length; z++) {
                    for (int pc = 0; pc < stationMin[z].length; pc++) {
                        if (stationMin[z][pc] > 0) {
                            stationMin[z][pc] = Math.max(0, stationMin[z][pc] - step);
                            if (stationMin[z][pc] == 0) {
                                finished++;
                                System.out.printf("Session ended on %s PC %d.\n", zones[z], (pc + 1));
                            }
                        }
                    }
                }
                System.out.printf("Advanced %d min (%d session(s) completed).\n", step, finished);

            } else if (choice == 3) {
                System.out.print("Zone (1-3) and PC (1-4): ");
                int z = scanner.nextInt() - 1;
                int pc = scanner.nextInt() - 1;

                if (!inBounds(z, pc, stationMin) || stationMin[z][pc] <= 0) {
                    System.out.println("No active session on that PC.");
                } else {
                    stationMin[z][pc] = 0;
                    System.out.printf("Cleared %s PC %d to FREE.\n", zones[z], (pc + 1));
                }

            } else if (choice == 4) {
                System.out.print("Zone (1-3) and PC (1-4): ");
                int z = scanner.nextInt() - 1;
                int pc = scanner.nextInt() - 1;

                if (!inBounds(z, pc, stationMin)) {
                    System.out.println("Out of range.");
                } else {
                    stationMin[z][pc] = (stationMin[z][pc] == -1) ? 0 : -1;
                    System.out.printf("%s PC %d set to %s.\n",
                            zones[z], (pc + 1), (stationMin[z][pc] == -1 ? "MAINT" : "FREE"));
                }

            } else if (choice == 5) {
                printRevenueSummary(zones, revenueInr);
                running = false;
            } else {
                System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }

    static boolean inBounds(int z, int pc, int[][] grid) {
        return z >= 0 && z < grid.length && pc >= 0 && pc < grid[z].length;
    }

    static void printGrid(String[] zones, double[] rates, double[] rev, int[][] mins) {
        System.out.println("\nZone (₹/hr)        | PC1    | PC2    | PC3    | PC4    | Revenue");
        System.out.println("-------------------+--------+--------+--------+--------+-----------");
        int freePcs = 0;

        for (int z = 0; z < zones.length; z++) {
            System.out.printf("%-12s %3.0f   | ", zones[z], rates[z]);
            for (int pc = 0; pc < mins[z].length; pc++) {
                String tag;
                if (mins[z][pc] == -1) {
                    tag = "MAINT";
                } else if (mins[z][pc] == 0) {
                    tag = "FREE";
                    freePcs++;
                } else {
                    tag = mins[z][pc] + "m";
                }
                System.out.printf("%-6s | ", tag);
            }
            System.out.printf("₹%7.2f\n", rev[z]);
        }
        System.out.println("Free PCs: " + freePcs);
    }

    static void printRevenueSummary(String[] zones, double[] rev) {
        double total = 0;
        System.out.println("\n=== SHIFT REVENUE SUMMARY ===");
        for (int z = 0; z < zones.length; z++) {
            total += rev[z];
            System.out.printf("• %-13s: ₹%.2f\n", zones[z], rev[z]);
        }
        System.out.printf("Total Café Revenue: ₹%.2f\n", total);
    }
}
