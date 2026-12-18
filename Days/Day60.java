package Days;

import java.util.Scanner;

public class Day60 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for garage levels, hourly parking fees (₹/hr), and EV tariff (₹/kWh)
        String[] levels = {"Level B2 (Slow AC)", "Level B1 (Fast AC)", "Level G (DC Fast)"};
        double[] parkingRatePerHr = {30.0, 45.0, 60.0};
        double[] chargerRatePerKwh = {14.0, 18.0, 24.0};

        int spotsPerLevel = 4;

        // Parallel 2D Arrays: rows = garage levels (3), columns = EV charging bays (4)
        String[][] plates = new String[levels.length][spotsPerLevel];      // null or "" when open
        int[][] hoursParked = new int[levels.length][spotsPerLevel];       // Elapsed parking hours
        double[][] kwhDelivered = new double[levels.length][spotsPerLevel]; // Energy dispensed (kWh)

        // Pre-populate sample active EV sessions
        plates[0][0] = "KA01AB1122"; hoursParked[0][0] = 4; kwhDelivered[0][0] = 22.0;
        plates[0][2] = "KA05CD3344"; hoursParked[0][2] = 2; kwhDelivered[0][2] = 11.5;

        plates[1][1] = "KA03EF5566"; hoursParked[1][1] = 3; kwhDelivered[1][1] = 28.0;

        plates[2][0] = "KA51GH7788"; hoursParked[2][0] = 1; kwhDelivered[2][0] = 42.0;
        plates[2][3] = "KA02JK9900"; hoursParked[2][3] = 2; kwhDelivered[2][3] = 65.5;

        double collectedRevenue = 0.0;
        boolean running = true;

        System.out.println("=== MULTI-LEVEL EV CHARGING PARKING GARAGE TRACKER ===");

        while (running) {
            printGarageMatrix(levels, parkingRatePerHr, chargerRatePerKwh, plates, hoursParked, kwhDelivered);

            System.out.println("\n1. Park & Plug In an EV");
            System.out.println("2. Log Additional Charging / Time Elapsed (All Active EVs)");
            System.out.println("3. Checkout EV, Generate Bill & Free Bay");
            System.out.println("4. Run Floor Occupancy & Unbilled Revenue Audit");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            if (choice == 1) {
                System.out.print("Select Level (1=B2 Slow, 2=B1 Fast AC, 3=G DC Fast): ");
                int lvl = scanner.nextInt() - 1;
                System.out.print("Select Bay (1-" + spotsPerLevel + "): ");
                int bay = scanner.nextInt() - 1;
                scanner.nextLine();

                if (!isValidBay(lvl, bay, levels.length, spotsPerLevel)) {
                    System.out.println("Invalid level or bay number.");
                    continue;
                }

                if (plates[lvl][bay] != null && !plates[lvl][bay].isEmpty()) {
                    System.out.println("Bay is already occupied by " + plates[lvl][bay] + ".");
                    continue;
                }

                System.out.print("Enter EV Registration Plate: ");
                String plate = scanner.nextLine().trim().toUpperCase();
                System.out.print("Enter initial energy dispensed (kWh, 0 if just plugged in): ");
                double initialKwh = scanner.nextDouble();

                if (plate.isEmpty() || initialKwh < 0) {
                    System.out.println("Invalid plate or negative kWh value.");
                    continue;
                }

                plates[lvl][bay] = plate;
                hoursParked[lvl][bay] = 1; // Minimum 1st hour billed on entry
                kwhDelivered[lvl][bay] = initialKwh;
                System.out.printf("🔌 Parked %s at %s, Bay %d.\n", plate, levels[lvl], (bay + 1));

            } else if (choice == 2) {
                System.out.print("Enter hours elapsed to add: ");
                int addHrs = scanner.nextInt();
                System.out.print("Enter average kWh added per active EV (0 if paused): ");
                double addKwh = scanner.nextDouble();

                if (addHrs <= 0 || addKwh < 0) {
                    System.out.println("Hours must be > 0 and kWh must be >= 0.");
                    continue;
                }

                int activeCount = 0;
                for (int r = 0; r < levels.length; r++) {
                    for (int c = 0; c < spotsPerLevel; c++) {
                        if (plates[r][c] != null && !plates[r][c].isEmpty()) {
                            hoursParked[r][c] += addHrs;
                            kwhDelivered[r][c] += addKwh;
                            activeCount++;
                        }
                    }
                }
                System.out.printf("Updated %d active EV session(s) (+%d hr, +%.1f kWh each).\n",
                        activeCount, addHrs, addKwh);

            } else if (choice == 3) {
                System.out.print("Select Level (1-3): ");
                int lvl = scanner.nextInt() - 1;
                System.out.print("Select Bay (1-" + spotsPerLevel + "): ");
                int bay = scanner.nextInt() - 1;

                if (!isValidBay(lvl, bay, levels.length, spotsPerLevel) ||
                        plates[lvl][bay] == null || plates[lvl][bay].isEmpty()) {
                    System.out.println("Selected bay is vacant or invalid.");
                    continue;
                }

                String plate = plates[lvl][bay];
                int hrs = hoursParked[lvl][bay];
                double kwh = kwhDelivered[lvl][bay];

                double parkingFee = hrs * parkingRatePerHr[lvl];
                double chargingFee = kwh * chargerRatePerKwh[lvl];
                double totalBill = parkingFee + chargingFee;

                System.out.println("\n================ EV BAY RECEIPT ================");
                System.out.printf("  Vehicle       : %s (%s, Bay %d)\n", plate, levels[lvl], (bay + 1));
                System.out.printf("  Parking Fee   : %d hr x ₹%.2f  = ₹%7.2f\n", hrs, parkingRatePerHr[lvl], parkingFee);
                System.out.printf("  Charging Fee  : %.1f kWh x ₹%.2f = ₹%7.2f\n", kwh, chargerRatePerKwh[lvl], chargingFee);
                System.out.printf("  TOTAL DUE     : ₹%7.2f\n", totalBill);
                System.out.println("================================================");

                collectedRevenue += totalBill;
                plates[lvl][bay] = null;
                hoursParked[lvl][bay] = 0;
                kwhDelivered[lvl][bay] = 0.0;
                System.out.println("Payment settled; bay is now open.");

            } else if (choice == 4) {
                runOccupancyAndRevenueAudit(levels, parkingRatePerHr, chargerRatePerKwh,
                        plates, hoursParked, kwhDelivered, collectedRevenue);

            } else if (choice == 5) {
                System.out.printf("Closing EV Garage Tracker. Total Settled Revenue: ₹%,.2f\n", collectedRevenue);
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    public static boolean isValidBay(int r, int c, int rows, int cols) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    // Renders the 2D level-by-bay occupancy matrix showing plate, hours, and kWh per spot
    public static void printGarageMatrix(String[] levels, double[] parkRates, double[] evRates,
                                         String[][] plates, int[][] hrs, double[][] kwh) {
        System.out.println("\n------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-19s | %-20s | %-20s | %-20s | %-20s\n",
                "Level (₹/hr | ₹/kWh)", "Bay 1", "Bay 2", "Bay 3", "Bay 4");
        System.out.println("------------------------------------------------------------------------------------------------------------");

        for (int r = 0; r < levels.length; r++) {
            String header = String.format("%s (%.0f|%.0f)", levels[r], parkRates[r], evRates[r]);
            System.out.printf("%-23s | ", truncate(header, 23));

            for (int c = 0; c < plates[r].length; c++) {
                String cell;
                if (plates[r][c] == null || plates[r][c].isEmpty()) {
                    cell = "[OPEN BAY]";
                } else {
                    cell = String.format("%s %dh/%.0f", plates[r][c], hrs[r][c], kwh[r][c]);
                }
                System.out.printf("%-20s | ", truncate(cell, 20));
            }
            System.out.println();
        }
        System.out.println("------------------------------------------------------------------------------------------------------------");
    }

    public static String truncate(String s, int maxLen) {
        if (s.length() <= maxLen) return s;
        return s.substring(0, maxLen - 3) + "...";
    }

    // Summarizes floor utilization, unbilled active charges, and total energy dispensed
    public static void runOccupancyAndRevenueAudit(String[] levels, double[] parkRates, double[] evRates,
                                                   String[][] plates, int[][] hrs, double[][] kwh,
                                                   double settledRevenue) {
        System.out.println("\n=== FLOOR OCCUPANCY & REVENUE AUDIT ===");
        double unbilledTotal = 0.0;
        double totalEnergyKwh = 0.0;
        int occupiedSpots = 0;
        int totalSpots = levels.length * plates[0].length;

        for (int r = 0; r < levels.length; r++) {
            int levelOccupied = 0;
            double levelEnergy = 0.0;
            double levelUnbilled = 0.0;

            for (int c = 0; c < plates[r].length; c++) {
                if (plates[r][c] != null && !plates[r][c].isEmpty()) {
                    levelOccupied++;
                    levelEnergy += kwh[r][c];
                    levelUnbilled += (hrs[r][c] * parkRates[r]) + (kwh[r][c] * evRates[r]);
                }
            }

            occupiedSpots += levelOccupied;
            totalEnergyKwh += levelEnergy;
            unbilledTotal += levelUnbilled;

            double utilPct = (levelOccupied * 100.0) / plates[r].length;
            System.out.printf("• %-19s: %d/%d occupied (%3.0f%%) | %.1f kWh active | Unbilled: ₹%,8.2f\n",
                    levels[r], levelOccupied, plates[r].length, utilPct, levelEnergy, levelUnbilled);
        }

        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("Total Occupancy: %d/%d bays | Active Energy: %.1f kWh\n",
                occupiedSpots, totalSpots, totalEnergyKwh);
        System.out.printf("Unbilled On-Floor: ₹%,.2f | Settled Revenue: ₹%,.2f\n",
                unbilledTotal, settledRevenue);
    }
}