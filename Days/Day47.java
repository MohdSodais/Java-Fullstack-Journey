package Days;

import java.util.Scanner;

public class Day47 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for categories and their monthly budget limits
        String[] categories = {"Groceries", "Dining Out", "Transport", "Utilities", "Entertainment"};
        double[] monthlyLimits = {400.00, 180.00, 150.00, 220.00, 120.00};
        String[] weeks = {"Week 1", "Week 2", "Week 3", "Week 4"};

        // 2D Array: rows = categories (5), columns = weeks of the month (4)
        double[][] expenses = new double[categories.length][weeks.length];

        // Pre-populate realistic sample transactions
        expenses[0][0] = 95.50;  expenses[0][1] = 110.25; expenses[0][2] = 88.00;
        expenses[1][0] = 45.00;  expenses[1][1] = 62.50;  expenses[1][2] = 55.00;
        expenses[2][0] = 35.00;  expenses[2][1] = 40.00;
        expenses[3][0] = 145.00; expenses[3][2] = 75.00;
        expenses[4][1] = 50.00;  expenses[4][2] = 85.00; // Over $120 limit!

        boolean running = true;
        System.out.println("=== MULTI-WEEK PERSONAL BUDGET & SPENDING MATRIX ===");

        while (running) {
            printSpendingMatrix(categories, weeks, expenses, monthlyLimits);

            System.out.println("\n1. Log an Expense (Add to Category & Week)");
            System.out.println("2. Update Monthly Budget Limit for a Category");
            System.out.println("3. View Budget Variance & Overspend Alerts");
            System.out.println("4. Find Highest Expense Spike (Peak Cell)");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Category (1-" + categories.length + "): ");
                int catIdx = scanner.nextInt() - 1;
                System.out.print("Select Week (1-" + weeks.length + "): ");
                int weekIdx = scanner.nextInt() - 1;

                if (catIdx < 0 || catIdx >= categories.length || weekIdx < 0 || weekIdx >= weeks.length) {
                    System.out.println("❌ Invalid category or week number.");
                    continue;
                }

                System.out.print("Enter expense amount ($): ");
                double amount = scanner.nextDouble();

                if (amount > 0) {
                    expenses[catIdx][weekIdx] += amount;
                    System.out.printf("✅ Added $%.2f to %s (%s).\n",
                            amount, categories[catIdx], weeks[weekIdx]);
                } else {
                    System.out.println("❌ Expense amount must be greater than $0.");
                }

            } else if (choice == 2) {
                System.out.print("Select Category to adjust cap (1-" + categories.length + "): ");
                int catIdx = scanner.nextInt() - 1;

                if (catIdx >= 0 && catIdx < categories.length) {
                    System.out.printf("Current limit for %s: $%.2f. Enter new limit ($): ",
                            categories[catIdx], monthlyLimits[catIdx]);
                    double newLimit = scanner.nextDouble();
                    if (newLimit > 0) {
                        monthlyLimits[catIdx] = newLimit;
                        System.out.println("🎯 Budget cap updated!");
                    } else {
                        System.out.println("❌ Limit must be positive.");
                    }
                } else {
                    System.out.println("❌ Invalid category number.");
                }

            } else if (choice == 3) {
                printVarianceReport(categories, expenses, monthlyLimits);

            } else if (choice == 4) {
                findHighestExpenseCell(categories, weeks, expenses);

            } else if (choice == 5) {
                System.out.println("Closing Budget Matrix. Stay on track with your financial goals!");
                running = false;
            } else {
                System.out.println("❌ Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Prints the full 2D matrix with row totals (category sums) and column totals (weekly sums)
    public static void printSpendingMatrix(String[] cats, String[] weeks, double[][] data, double[] limits) {
        System.out.println("\n--------------------------------------------------------------------------------------");
        System.out.printf("ID | %-14s | %-9s | %-9s | %-9s | %-9s | %-10s | %-9s\n",
                "Category", weeks[0], weeks[1], weeks[2], weeks[3], "Total", "Budget");
        System.out.println("--------------------------------------------------------------------------------------");

        double[] weeklyTotals = new double[weeks.length];
        double grandTotal = 0;

        for (int r = 0; r < cats.length; r++) {
            double rowSum = 0;
            System.out.printf("%-2d | %-14s | ", (r + 1), cats[r]);

            for (int c = 0; c < weeks.length; c++) {
                System.out.printf("$%-8.2f | ", data[r][c]);
                rowSum += data[r][c];
                weeklyTotals[c] += data[r][c];
            }

            grandTotal += rowSum;
            String flag = (rowSum > limits[r]) ? "!" : " ";
            System.out.printf("$%-8.2f%s | $%-8.2f\n", rowSum, flag, limits[r]);
        }

        System.out.println("--------------------------------------------------------------------------------------");
        System.out.printf("   | %-14s | ", "Weekly Total");
        for (int c = 0; c < weeks.length; c++) {
            System.out.printf("$%-8.2f | ", weeklyTotals[c]);
        }
        System.out.printf("$%-9.2f |\n", grandTotal);
        System.out.println("--------------------------------------------------------------------------------------");
    }

    // Compares each category's 4-week total against its parallel monthlyLimits[] cap
    public static void printVarianceReport(String[] cats, double[][] data, double[] limits) {
        System.out.println("\n=== BUDGET VARIANCE & OVERSPEND REPORT ===");
        for (int r = 0; r < cats.length; r++) {
            double spent = 0;
            for (int c = 0; c < data[r].length; c++) {
                spent += data[r][c];
            }

            double diff = limits[r] - spent;
            double pctUsed = (spent / limits[r]) * 100.0;

            if (diff >= 0) {
                System.out.printf("✅ %-14s: Used $%.2f / $%.2f (%.0f%%) — $%.2f remaining\n",
                        cats[r], spent, limits[r], pctUsed, diff);
            } else {
                System.out.printf("🚨 %-14s: Used $%.2f / $%.2f (%.0f%%) — OVER BUDGET by $%.2f!\n",
                        cats[r], spent, limits[r], pctUsed, Math.abs(diff));
            }
        }
    }

    // Scans the entire 2D matrix to pinpoint the single highest weekly category spend
    public static void findHighestExpenseCell(String[] cats, String[] weeks, double[][] data) {
        int maxR = 0;
        int maxC = 0;

        for (int r = 0; r < data.length; r++) {
            for (int c = 0; c < data[r].length; c++) {
                if (data[r][c] > data[maxR][maxC]) {
                    maxR = r;
                    maxC = c;
                }
            }
        }

        System.out.printf("\n📈 Peak Single-Week Expense: $%.2f on %s during %s.\n",
                data[maxR][maxC], cats[maxR], weeks[maxC]);
    }
}
