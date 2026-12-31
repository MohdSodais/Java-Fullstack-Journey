package Days;

import java.util.Scanner;

public class Day68 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for café zones, hourly booth rate (₹), and active booked booths
        String[] zones = {"Duo Pods", "Squad Cage", "Stream Suite"};
        double[] hourlyRate = {240.0, 500.0, 750.0};
        int[] bookedCount = {2, 1, 1};

        // 2D Array: rows = zones (3), columns = booths (4) — deposit held (₹)
        // -1.0 = Out of service, 0.0 = Available, >0.0 = Reserved (deposit amount)
        double[][] deposits = {
                {100.0,   0.0, 100.0,   0.0},
                {  0.0, 250.0,   0.0,  -1.0},
                {350.0,   0.0,   0.0,   0.0}
        };

        double collectedFees = 2900.0;
        boolean running = true;
        System.out.println("=== GAMING CAFE BOOTH RESERVATION & DEPOSIT MATRIX ===");

        while (running) {
            printGrid(zones, hourlyRate, bookedCount, deposits);

            System.out.println("\n1. Reserve Booth  \n2. Check In & Bill  \n3. Forfeit No-Show  \n4. Toggle Maint  \n5. Exit");
            System.out.print("Choice: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Zone (1-3) and Booth (1-4): ");
                int z = scanner.nextInt() - 1;
                int b = scanner.nextInt() - 1;

                if (!inBounds(z, b, deposits)) {
                    System.out.println("Out of range.");
                    continue;
                }
                if (deposits[z][b] < 0) {
                    System.out.println("Booth is under maintenance.");
                    continue;
                }
                if (deposits[z][b] > 0) {
                    System.out.println("Booth is already reserved.");
                    continue;
                }

                System.out.print("Deposit amount (₹, 50-2000): ");
                double dep = scanner.nextDouble();
                if (dep < 50 || dep > 2000) {
                    System.out.println("Invalid deposit amount.");
                    continue;
                }

                deposits[z][b] = dep;
                bookedCount[z]++;
                System.out.printf("Reserved %s Booth %d (Deposit ₹%.2f).\n", zones[z], (b + 1), dep);

            } else if (choice == 2) {
                System.out.print("Zone (1-3) and Booth (1-4): ");
                int z = scanner.nextInt() - 1;
                int b = scanner.nextInt() - 1;

                if (!inBounds(z, b, deposits) || deposits[z][b] <= 0) {
                    System.out.println("No active reservation on that booth.");
                    continue;
                }

                System.out.print("Session hours (1-8): ");
                int hours = scanner.nextInt();
                if (hours < 1 || hours > 8) {
                    System.out.println("Invalid hours.");
                    continue;
                }

                double gross = hours * hourlyRate[z];
                double balanceDue = Math.max(0.0, gross - deposits[z][b]);
                collectedFees += gross;
                deposits[z][b] = 0.0;
                bookedCount[z] = Math.max(0, bookedCount[z] - 1);

                System.out.printf("Checked in %s Booth %d: Gross ₹%.2f | Balance due after deposit: ₹%.2f.\n",
                        zones[z], (b + 1), gross, balanceDue);

            } else if (choice == 3) {
                System.out.print("Zone (1-3) and Booth (1-4): ");
                int z = scanner.nextInt() - 1;
                int b = scanner.nextInt() - 1;

                if (!inBounds(z, b, deposits) || deposits[z][b] <= 0) {
                    System.out.println("No deposit to forfeit.");
                } else {
                    double forfeited = deposits[z][b];
                    collectedFees += forfeited;
                    deposits[z][b] = 0.0;
                    bookedCount[z] = Math.max(0, bookedCount[z] - 1);
                    System.out.printf("Forfeited ₹%.2f deposit on %s Booth %d.\n",
                            forfeited, zones[z], (b + 1));
                }

            } else if (choice == 4) {
                System.out.print("Zone (1-3) and Booth (1-4): ");
                int z = scanner.nextInt() - 1;
                int b = scanner.nextInt() - 1;

                if (!inBounds(z, b, deposits)) {
                    System.out.println("Out of range.");
                } else if (deposits[z][b] > 0) {
                    System.out.println("Settle or forfeit the reservation before maintenance.");
                } else {
                    deposits[z][b] = (deposits[z][b] < 0) ? 0.0 : -1.0;
                    System.out.printf(" %s Booth %d set to %s.\n",
                            zones[z], (b + 1), (deposits[z][b] < 0 ? "MAINT" : "OPEN"));
                }

            } else if (choice == 5) {
                printAudit(zones, bookedCount, deposits, collectedFees);
                running = false;
            } else {
                System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }

    static boolean inBounds(int z, int b, double[][] grid) {
        return z >= 0 && z < grid.length && b >= 0 && b < grid[z].length;
    }

    static void printGrid(String[] zones, double[] rates, int[] booked, double[][] deposits) {
        System.out.println("\nZone (₹/hr, Booked) | B1      | B2      | B3      | B4");
        System.out.println("--------------------+---------+---------+---------+---------");
        int openBooths = 0;

        for (int z = 0; z < zones.length; z++) {
            System.out.printf("%-12s %3.0f %d/4 | ", zones[z], rates[z], booked[z]);
            for (int b = 0; b < deposits[z].length; b++) {
                double val = deposits[z][b];
                if (val < 0) {
                    System.out.printf("%-7s | ", "MAINT");
                } else if (val == 0.0) {
                    openBooths++;
                    System.out.printf("%-7s | ", "OPEN");
                } else {
                    System.out.printf("₹%-6.0f | ", val);
                }
            }
            System.out.println();
        }
        System.out.println("Open booths: " + openBooths);
    }

    static void printAudit(String[] zones, int[] booked, double[][] deposits, double fees) {
        double heldDeposits = 0.0;
        for (int z = 0; z < zones.length; z++) {
            for (double d : deposits[z]) {
                if (d > 0.0) heldDeposits += d;
            }
        }
        System.out.println("\n=== BOOTH DEPOSIT & FEE AUDIT ===");
        for (int z = 0; z < zones.length; z++) {
            System.out.printf("• %-12s: %d/4 reserved\n", zones[z], booked[z]);
        }
        System.out.printf("Held Deposits: ₹%.2f | Collected Fees/Forfeits: ₹%.2f\n", heldDeposits, fees);
    }
}
