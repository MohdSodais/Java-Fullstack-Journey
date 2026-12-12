package Days;

import java.util.Scanner;

public class Day54{
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for delivery trucks and their baseline expected efficiency (km/L)
        String[] truckIds = {"TRK-101 (Tata 407)", "TRK-102 (Eicher Pro)", "TRK-103 (Mahindra)", "TRK-104 (BharatBenz)"};
        double[] targetKmPerLiter = {8.5, 6.2, 9.0, 4.8}; // Minimum healthy fuel economy benchmark
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri"};
        double dieselPricePerLiter = 91.50; // ₹ per liter

        // Parallel 2D Arrays: rows = trucks (4), columns = workdays (5)
        double[][] distanceKm = new double[truckIds.length][days.length];
        double[][] fuelLiters = new double[truckIds.length][days.length];

        // Pre-populate realistic weekly trip logs
        distanceKm[0] = new double[]{145.0, 160.0, 130.0, 175.0, 150.0};
        fuelLiters[0] = new double[]{16.5,  18.2,  14.8,  20.0,  17.0}; // Healthy (~8.8 km/L)

        distanceKm[1] = new double[]{210.0, 240.0, 195.0, 225.0, 230.0};
        fuelLiters[1] = new double[]{38.0,  43.5,  36.0,  41.0,  42.0}; // Below 6.2 km/L target!

        distanceKm[2] = new double[]{110.0, 125.0, 115.0, 130.0, 120.0};
        fuelLiters[2] = new double[]{11.8,  13.5,  12.4,  14.0,  12.8}; // Healthy (~9.3 km/L)

        distanceKm[3] = new double[]{280.0, 310.0, 295.0, 320.0, 275.0};
        fuelLiters[3] = new double[]{56.0,  62.0,  59.0,  64.5,  55.0}; // Healthy (~4.97 km/L)

        boolean running = true;
        System.out.println("=== DELIVERY FLEET MILEAGE & FUEL EFFICIENCY MATRIX ===");
        System.out.printf("Current Diesel Rate: ₹%.2f / Liter\n", dieselPricePerLiter);

        while (running) {
            printFleetMatrix(truckIds, targetKmPerLiter, days, distanceKm, fuelLiters);

            System.out.println("\n1. Log / Update Daily Trip (Distance km & Fuel Liters)");
            System.out.println("2. Update Diesel Price per Liter (₹)");
            System.out.println("3. Run Fuel Economy & Engine Maintenance Audit");
            System.out.println("4. View Daily Fleet Fuel Spend & Longest Haul Report");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Truck (1-" + truckIds.length + "): ");
                int truckIdx = scanner.nextInt() - 1;
                System.out.print("Select Day (1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri): ");
                int dayIdx = scanner.nextInt() - 1;

                if (truckIdx < 0 || truckIdx >= truckIds.length || dayIdx < 0 || dayIdx >= days.length) {
                    System.out.println("Invalid truck or day number.");
                    continue;
                }

                System.out.print("Enter distance covered (km): ");
                double km = scanner.nextDouble();
                System.out.print("Enter fuel consumed (liters): ");
                double liters = scanner.nextDouble();

                if (km < 0 || liters < 0 || (km > 0 && liters == 0)) {
                    System.out.println("Invalid trip values (distance and fuel must be non-negative, and fuel > 0 if distance > 0).");
                    continue;
                }

                distanceKm[truckIdx][dayIdx] = km;
                fuelLiters[truckIdx][dayIdx] = liters;
                double tripMpg = (liters > 0) ? (km / liters) : 0.0;
                System.out.printf("Updated %s on %s: %.1f km | %.1f L (%.2f km/L).\n",
                        truckIds[truckIdx], days[dayIdx], km, liters, tripMpg);

            } else if (choice == 2) {
                System.out.printf("Current diesel price: ₹%.2f/L. Enter new price (₹): ", dieselPricePerLiter);
                double newPrice = scanner.nextDouble();
                if (newPrice > 0) {
                    dieselPricePerLiter = newPrice;
                    System.out.printf("Diesel rate updated to ₹%.2f/L.\n", dieselPricePerLiter);
                } else {
                    System.out.println("Price must be greater than zero.");
                }

            } else if (choice == 3) {
                runEfficiencyAudit(truckIds, targetKmPerLiter, distanceKm, fuelLiters, dieselPricePerLiter);

            } else if (choice == 4) {
                printDailyFleetSpend(truckIds, days, distanceKm, fuelLiters, dieselPricePerLiter);

            } else if (choice == 5) {
                System.out.println("Closing Fleet Fuel Matrix. Drive safely!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Displays distance (km) and fuel (L) per day alongside each truck's overall weekly km/L efficiency
    public static void printFleetMatrix(String[] trucks, double[] targets, String[] days,
                                        double[][] km, double[][] liters) {
        System.out.println("\n---------------------------------------------------------------------------------------------------------");
        System.out.printf("ID | %-20s | %-11s | %-11s | %-11s | %-11s | %-11s | %-10s\n",
                "Truck", days[0], days[1], days[2], days[3], days[4], "Avg km/L");
        System.out.println("---------------------------------------------------------------------------------------------------------");

        for (int r = 0; r < trucks.length; r++) {
            double totalKm = 0;
            double totalL = 0;
            System.out.printf("%-2d | %-20s | ", (r + 1), trucks[r]);

            for (int c = 0; c < days.length; c++) {
                totalKm += km[r][c];
                totalL += liters[r][c];
                System.out.printf("%4.0fkm/%3.0fL | ", km[r][c], liters[r][c]);
            }

            double avgEff = (totalL > 0) ? (totalKm / totalL) : 0.0;
            String flag = (totalL > 0 && avgEff < targets[r]) ? "!" : " ";
            System.out.printf("%6.2f%s\n", avgEff, flag);
        }
        System.out.println("---------------------------------------------------------------------------------------------------------");
        System.out.println("! = Fuel economy below target benchmark (Service Check Recommended)");
    }

    // Compares each truck's actual weekly km/L against its parallel targetKmPerLiter[] benchmark
    public static void runEfficiencyAudit(String[] trucks, double[] targets,
                                          double[][] km, double[][] liters, double fuelRate) {
        System.out.println("\n=== FLEET FUEL ECONOMY & MAINTENANCE AUDIT ===");
        for (int r = 0; r < trucks.length; r++) {
            double sumKm = 0;
            double sumL = 0;
            for (int c = 0; c < km[r].length; c++) {
                sumKm += km[r][c];
                sumL += liters[r][c];
            }

            double actualEff = (sumL > 0) ? (sumKm / sumL) : 0.0;
            double fuelCost = sumL * fuelRate;

            if (sumL > 0 && actualEff < targets[r]) {
                double expectedLiters = sumKm / targets[r];
                double excessCost = (sumL - expectedLiters) * fuelRate;
                System.out.printf("%-20s: %.2f km/L (Target: %.1f) — LOW EFFICIENCY! Wasted ₹%.2f in excess diesel.\n",
                        trucks[r], actualEff, targets[r], excessCost);
            } else {
                System.out.printf("%-20s: %.2f km/L (Target: %.1f) — Optimal | Weekly Fuel: ₹%,.2f\n",
                        trucks[r], actualEff, targets[r], fuelCost);
            }
        }
    }

    // Aggregates column sums across trucks for daily fleet cost and finds the single longest trip cell
    public static void printDailyFleetSpend(String[] trucks, String[] days,
                                            double[][] km, double[][] liters, double fuelRate) {
        System.out.println("\n=== DAILY FLEET FUEL SPEND & DISTANCE REPORT ===");
        double weeklyCost = 0;
        int peakR = 0, peakC = 0;

        for (int c = 0; c < days.length; c++) {
            double dayKm = 0;
            double dayLiters = 0;
            for (int r = 0; r < trucks.length; r++) {
                dayKm += km[r][c];
                dayLiters += liters[r][c];
                if (km[r][c] > km[peakR][peakC]) {
                    peakR = r;
                    peakC = c;
                }
            }
            double dayCost = dayLiters * fuelRate;
            weeklyCost += dayCost;
            System.out.printf("• %-4s: %6.1f km driven | %5.1f L consumed | Fuel Cost: ₹%,8.2f\n",
                    days[c], dayKm, dayLiters, dayCost);
        }

        System.out.println("-------------------------------------------------------------------");
        System.out.printf("Total Weekly Fleet Fuel Spend: ₹%,.2f\n", weeklyCost);
        System.out.printf("Longest Single-Day Haul: %.1f km by %s on %s\n",
                km[peakR][peakC], trucks[peakR], days[peakC]);
    }
}
