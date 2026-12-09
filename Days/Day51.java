package Days;

import java.util.Scanner;

public class Day51 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for appliances and time-of-use electricity rates ($/kWh)
        String[] appliances = {"Central HVAC", "Water Heater", "EV Charger", "Kitchen Oven", "Home Office"};
        String[] timeBlocks = {"00:00-06:00", "06:00-12:00", "12:00-18:00", "18:00-24:00"};
        double[] tariffRates = {0.10, 0.18, 0.22, 0.34}; // Evening peak (18:00-24:00) costs 3.4x overnight
        double maxBlockCapacityKwh = 15.0; // Circuit safety threshold per 6-hour block

        // 2D Array: rows = appliances (5), columns = 6-hour daily blocks (4)
        double[][] kwhMatrix = new double[appliances.length][timeBlocks.length];

        // Pre-populate realistic daily energy profile (kWh)
        kwhMatrix[0][0] = 3.2; kwhMatrix[0][1] = 4.5; kwhMatrix[0][2] = 6.8; kwhMatrix[0][3] = 5.4;
        kwhMatrix[1][1] = 3.0; kwhMatrix[1][3] = 2.5;
        kwhMatrix[2][3] = 7.5; // Heavy EV charging during expensive peak hours!
        kwhMatrix[3][1] = 1.2; kwhMatrix[3][3] = 2.8;
        kwhMatrix[4][1] = 1.8; kwhMatrix[4][2] = 2.1;

        boolean running = true;
        System.out.println("=== SMART HOME ENERGY & PEAK-LOAD ANALYZER ===");
        System.out.println("Circuit Safety Limit: " + maxBlockCapacityKwh + " kWh per 6-hour block.\n");

        while (running) {
            printEnergyGrid(appliances, timeBlocks, tariffRates, kwhMatrix, maxBlockCapacityKwh);

            System.out.println("\n1. Log / Update Appliance Usage (kWh)");
            System.out.println("2. Shift Appliance Load Between Time Blocks (Peak-Shaving)");
            System.out.println("3. View Itemized Electricity Cost & Tariff Breakdown");
            System.out.println("4. Run Circuit Overload & Peak-Saving Audit");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Appliance (1-" + appliances.length + "): ");
                int appIdx = scanner.nextInt() - 1;
                System.out.print("Select Time Block (1=Night, 2=Morning, 3=Afternoon, 4=Evening Peak): ");
                int blockIdx = scanner.nextInt() - 1;

                if (appIdx < 0 || appIdx >= appliances.length || blockIdx < 0 || blockIdx >= timeBlocks.length) {
                    System.out.println("Invalid appliance or time block.");
                    continue;
                }

                System.out.print("Enter new kWh reading for this block: ");
                double kwh = scanner.nextDouble();

                if (kwh >= 0) {
                    kwhMatrix[appIdx][blockIdx] = kwh;
                    System.out.printf("Set %s usage during %s to %.2f kWh.\n",
                            appliances[appIdx], timeBlocks[blockIdx], kwh);
                } else {
                    System.out.println("kWh cannot be negative.");
                }

            } else if (choice == 2) {
                System.out.print("Select Appliance to shift (1-" + appliances.length + "): ");
                int appIdx = scanner.nextInt() - 1;
                System.out.print("Move FROM Time Block (1-4): ");
                int fromBlock = scanner.nextInt() - 1;
                System.out.print("Move TO Time Block (1-4): ");
                int toBlock = scanner.nextInt() - 1;

                if (appIdx < 0 || appIdx >= appliances.length ||
                        fromBlock < 0 || fromBlock >= timeBlocks.length ||
                        toBlock < 0 || toBlock >= timeBlocks.length || fromBlock == toBlock) {
                    System.out.println("Invalid appliance or block selection.");
                    continue;
                }

                double loadToShift = kwhMatrix[appIdx][fromBlock];
                if (loadToShift == 0) {
                    System.out.println(appliances[appIdx] + " has 0.00 kWh scheduled in " + timeBlocks[fromBlock] + ".");
                    continue;
                }

                kwhMatrix[appIdx][toBlock] += loadToShift;
                kwhMatrix[appIdx][fromBlock] = 0.0;

                double costDelta = loadToShift * (tariffRates[toBlock] - tariffRates[fromBlock]);
                System.out.printf("⚡ Shifted %.2f kWh of %s from %s to %s.\n",
                        loadToShift, appliances[appIdx], timeBlocks[fromBlock], timeBlocks[toBlock]);
                if (costDelta < 0) {
                    System.out.printf("Daily bill savings: $%.2f!\n", Math.abs(costDelta));
                } else {
                    System.out.printf("Daily bill increase: +$%.2f.\n", costDelta);
                }

            } else if (choice == 3) {
                printCostReport(appliances, tariffRates, kwhMatrix);

            } else if (choice == 4) {
                runCircuitAudit(appliances, timeBlocks, tariffRates, kwhMatrix, maxBlockCapacityKwh);

            } else if (choice == 5) {
                System.out.println("Closing Smart Home Energy Analyzer. Stay energy-smart!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Displays the 2D appliance-by-time-block matrix with column load warnings
    public static void printEnergyGrid(String[] apps, String[] blocks, double[] rates,
                                       double[][] matrix, double maxCap) {
        System.out.println("\n------------------------------------------------------------------------------------------");
        System.out.printf("ID | %-14s | %-11s | %-11s | %-11s | %-11s | %-9s\n",
                "Appliance", blocks[0], blocks[1], blocks[2], blocks[3], "Total kWh");
        System.out.printf("   | %-14s | ($%.2f/kWh) | ($%.2f/kWh) | ($%.2f/kWh) | ($%.2f/kWh) |\n",
                "Tariff Rate", rates[0], rates[1], rates[2], rates[3]);
        System.out.println("------------------------------------------------------------------------------------------");

        double[] blockTotals = new double[blocks.length];
        double totalDailyKwh = 0;

        for (int r = 0; r < apps.length; r++) {
            double appSum = 0;
            System.out.printf("%-2d | %-14s | ", (r + 1), apps[r]);
            for (int c = 0; c < blocks.length; c++) {
                System.out.printf("%7.2f kWh | ", matrix[r][c]);
                appSum += matrix[r][c];
                blockTotals[c] += matrix[r][c];
            }
            totalDailyKwh += appSum;
            System.out.printf("%6.2f kWh\n", appSum);
        }

        System.out.println("------------------------------------------------------------------------------------------");
        System.out.printf("   | %-14s | ", "Block Load");
        for (int c = 0; c < blocks.length; c++) {
            String alert = (blockTotals[c] > maxCap) ? "!" : " ";
            System.out.printf("%6.2f kWh%s | ", blockTotals[c], alert);
        }
        System.out.printf("%6.2f kWh\n", totalDailyKwh);
        System.out.println("------------------------------------------------------------------------------------------");
    }

    // Computes weighted dollar cost per appliance by multiplying each cell by tariffRates[c]
    public static void printCostReport(String[] apps, double[] rates, double[][] matrix) {
        System.out.println("\n=== DAILY & MONTHLY PROJECTED COST BREAKDOWN ===");
        double totalDailyCost = 0;

        for (int r = 0; r < apps.length; r++) {
            double appCost = 0;
            for (int c = 0; c < rates.length; c++) {
                appCost += matrix[r][c] * rates[c];
            }
            totalDailyCost += appCost;
            System.out.printf("• %-14s: $%.2f / day  ($%.2f / 30-day month)\n",
                    apps[r], appCost, appCost * 30);
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("Total Projected Bill: $%.2f / day  ($%.2f / month)\n",
                totalDailyCost, totalDailyCost * 30);
    }

    // Checks each time-block column for breaker overload and identifies peak-hour optimization targets
    public static void runCircuitAudit(String[] apps, String[] blocks, double[] rates,
                                       double[][] matrix, double maxCap) {
        System.out.println("\n=== CIRCUIT BREAKER & PEAK-SHAVING AUDIT ===");
        boolean anyOverload = false;

        for (int c = 0; c < blocks.length; c++) {
            double blockLoad = 0;
            for (int r = 0; r < apps.length; r++) {
                blockLoad += matrix[r][c];
            }
            if (blockLoad > maxCap) {
                System.out.printf("OVERLOAD RISK in %s: %.2f kWh exceeds %.2f kWh circuit limit!\n",
                        blocks[c], blockLoad, maxCap);
                anyOverload = true;
            }
        }
        if (!anyOverload) {
            System.out.println("All 6-hour time blocks are safely within the " + maxCap + " kWh limit.");
        }

        // Find highest-consuming appliance during the most expensive evening block (index 3)
        int peakCol = 3;
        int topAppRow = 0;
        for (int r = 1; r < apps.length; r++) {
            if (matrix[r][peakCol] > matrix[topAppRow][peakCol]) {
                topAppRow = r;
            }
        }

        if (matrix[topAppRow][peakCol] > 0) {
            double potentialSavings = matrix[topAppRow][peakCol] * (rates[peakCol] - rates[0]);
            System.out.printf("💡 Tip: Shifting %s (%.2f kWh) from %s to %s saves $%.2f/day ($%.2f/month).\n",
                    apps[topAppRow], matrix[topAppRow][peakCol],
                    blocks[peakCol], blocks[0], potentialSavings, potentialSavings * 30);
        }
    }
}
