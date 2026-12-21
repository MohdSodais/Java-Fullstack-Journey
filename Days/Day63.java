package Days;

import java.util.Scanner;

public class Day63 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for baristas and their tip-share weights (e.g., 1.0 = standard, 1.25 = lead)
        String[] staff = {"Maya", "Liam", "Noor", "Owen"};
        double[] shareWeight = {1.25, 1.0, 1.0, 0.75};

        String[] shifts = {"Morning", "Midday", "Evening"};

        // 2D Array: rows = staff (4), columns = shifts (3) — tips collected/credited (₹)
        double[][] tips = {
                {420.0, 0.0,   310.0},
                {290.0, 350.0, 0.0},
                {0.0,   340.0, 280.0},
                {210.0, 0.0,   195.0}
        };

        boolean running = true;
        System.out.println("=== COFFEE SHOP TIP JAR & SHIFT PAYOUT TRACKER ===");

        while (running) {
            printTipGrid(staff, shareWeight, shifts, tips);

            System.out.println("\n1. Add Tip to Staff/Shift\n2. Pool & Redistribute a Shift\n3. Payout Summary\n4. Exit");
            System.out.print("Choice: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Staff (1-4) and Shift (1=Morning, 2=Midday, 3=Evening): ");
                int s = scanner.nextInt() - 1;
                int sh = scanner.nextInt() - 1;

                if (!inBounds(s, sh, tips)) {
                    System.out.println("Out of range.");
                    continue;
                }

                System.out.print("Tip amount (₹): ");
                double amt = scanner.nextDouble();
                if (amt <= 0) {
                    System.out.println("Amount must be positive.");
                } else {
                    tips[s][sh] += amt;
                    System.out.printf("Added ₹%.2f to %s (%s).\n", amt, staff[s], shifts[sh]);
                }

            } else if (choice == 2) {
                System.out.print("Shift to pool & split by weight (1-3): ");
                int sh = scanner.nextInt() - 1;
                if (sh < 0 || sh >= shifts.length) {
                    System.out.println("Invalid shift.");
                    continue;
                }

                double pool = getColumnSum(tips, sh);
                double weightSum = getArraySum(shareWeight);
                for (int s = 0; s < staff.length; s++) {
                    tips[s][sh] = (pool * shareWeight[s]) / weightSum;
                }
                System.out.printf("Redistributed ₹%.2f %s pool by weight.\n", pool, shifts[sh]);

            } else if (choice == 3) {
                printPayoutSummary(staff, shareWeight, tips);

            } else if (choice == 4) {
                running = false;
            } else {
                System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }

    static boolean inBounds(int r, int c, double[][] grid) {
        return r >= 0 && r < grid.length && c >= 0 && c < grid[r].length;
    }

    static double getColumnSum(double[][] grid, int col) {
        double sum = 0;
        for (int r = 0; r < grid.length; r++) {
            sum += grid[r][col];
        }
        return sum;
    }

    static double getArraySum(double[] arr) {
        double sum = 0;
        for (double v : arr) {
            sum += v;
        }
        return sum;
    }

    static void printTipGrid(String[] staff, double[] weights, String[] shifts, double[][] tips) {
        System.out.println("\nStaff (Wt)    | Morning  | Midday   | Evening  | Total");
        System.out.println("--------------+----------+----------+----------+---------");
        double grandTotal = 0;

        for (int r = 0; r < staff.length; r++) {
            double rowSum = 0;
            System.out.printf("%-8s(%4.2f)| ", staff[r], weights[r]);
            for (int c = 0; c < tips[r].length; c++) {
                System.out.printf("%8.2f | ", tips[r][c]);
                rowSum += tips[r][c];
            }
            grandTotal += rowSum;
            System.out.printf("%7.2f\n", rowSum);
        }
        System.out.printf("Grand Total Tips: ₹%.2f\n", grandTotal);
    }

    static void printPayoutSummary(String[] staff, double[] weights, double[][] tips) {
        System.out.println("\n=== SHIFT PAYOUT SUMMARY ===");
        for (int r = 0; r < staff.length; r++) {
            double total = 0;
            for (double v : tips[r]) total += v;
            System.out.printf("• %-6s (wt %.2f): ₹%.2f\n", staff[r], weights[r], total);
        }
    }
}