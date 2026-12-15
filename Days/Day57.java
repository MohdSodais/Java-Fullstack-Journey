package Days;

import java.util.Scanner;

public class Day57 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for aircraft hold sections, max compartment limits (kg),
        // and distance from datum in meters (negative = forward of CG, positive = aft of CG)
        String[] sections = {"Forward Hold", "Center Hold", "Aft Hold"};
        double[] maxSectionWeight = {3500.0, 4800.0, 3200.0};
        double[] momentArmMeters = {-4.2, 0.3, 4.6};

        String[] bays = {"Bay 1", "Bay 2", "Bay 3"};

        // 2D Array: rows = aircraft hold sections (3), columns = cargo bays (3)
        double[][] cargoKg = new double[sections.length][bays.length];

        // Pre-populate sample freight load (kg)
        cargoKg[0] = new double[]{1100.0, 950.0, 0.0};
        cargoKg[1] = new double[]{1400.0, 1250.0, 1100.0};
        cargoKg[2] = new double[]{900.0, 1050.0, 850.0}; // Heavy aft load -> check CG trim!

        // Safe Center-of-Gravity (CG) envelope bounds in meters from datum
        double minSafeCgMeters = -0.85;
        double maxSafeCgMeters = 0.85;

        boolean running = true;
        System.out.println("=== CARGO AIRCRAFT HOLD BAY WEIGHT & BALANCE MATRIX ===");
        System.out.printf("Safe CG Trim Envelope: [%.2f m to +%.2f m] from datum\n\n",
                minSafeCgMeters, maxSafeCgMeters);

        while (running) {
            printCargoGrid(sections, bays, cargoKg, maxSectionWeight);

            System.out.println("\n1. Load Cargo Pallet into a Hold Bay");
            System.out.println("2. Unload / Remove Cargo from a Hold Bay");
            System.out.println("3. Shift Cargo Between Bays (CG Trim Adjustment)");
            System.out.println("4. Run Weight & Center-of-Gravity (CG) Flight Audit");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Section (1=Forward, 2=Center, 3=Aft): ");
                int secIdx = scanner.nextInt() - 1;
                System.out.print("Select Bay (1=Bay 1, 2=Bay 2, 3=Bay 3): ");
                int bayIdx = scanner.nextInt() - 1;

                if (!isValidBay(secIdx, bayIdx, sections.length, bays.length)) {
                    System.out.println("Invalid section or bay number.");
                    continue;
                }

                double secUsed = getSectionWeight(cargoKg, secIdx);
                double secRoom = maxSectionWeight[secIdx] - secUsed;
                System.out.printf("Section %s capacity left: %.1f kg. Enter pallet weight (kg): ",
                        sections[secIdx], secRoom);
                double weight = scanner.nextDouble();

                if (weight <= 0) {
                    System.out.println("Pallet weight must be greater than 0 kg.");
                } else if (weight > secRoom) {
                    System.out.printf("OVERWEIGHT BLOCKED: Adding %.1f kg would exceed %s limit (%.1f kg)!\n",
                            weight, sections[secIdx], maxSectionWeight[secIdx]);
                } else {
                    cargoKg[secIdx][bayIdx] += weight;
                    System.out.printf("Loaded %.1f kg into %s — %s (Bay total: %.1f kg).\n",
                            weight, sections[secIdx], bays[bayIdx], cargoKg[secIdx][bayIdx]);
                }

            } else if (choice == 2) {
                System.out.print("Select Section (1-3): ");
                int secIdx = scanner.nextInt() - 1;
                System.out.print("Select Bay (1-3): ");
                int bayIdx = scanner.nextInt() - 1;

                if (!isValidBay(secIdx, bayIdx, sections.length, bays.length)) {
                    System.out.println("Invalid section or bay number.");
                    continue;
                }

                System.out.printf("Current weight in %s (%s): %.1f kg. Enter weight to unload (kg): ",
                        sections[secIdx], bays[bayIdx], cargoKg[secIdx][bayIdx]);
                double unloadKg = scanner.nextDouble();

                if (unloadKg <= 0 || unloadKg > cargoKg[secIdx][bayIdx]) {
                    System.out.println("Unload weight must be between 1 and " + cargoKg[secIdx][bayIdx] + " kg.");
                } else {
                    cargoKg[secIdx][bayIdx] -= unloadKg;
                    System.out.printf("Unloaded %.1f kg from %s (%s).\n",
                            unloadKg, sections[secIdx], bays[bayIdx]);
                }

            } else if (choice == 3) {
                System.out.print("Source Section (1-3) and Bay (1-3): ");
                int srcS = scanner.nextInt() - 1;
                int srcB = scanner.nextInt() - 1;
                System.out.print("Destination Section (1-3) and Bay (1-3): ");
                int dstS = scanner.nextInt() - 1;
                int dstB = scanner.nextInt() - 1;

                if (!isValidBay(srcS, srcB, sections.length, bays.length) ||
                        !isValidBay(dstS, dstB, sections.length, bays.length)) {
                    System.out.println("Invalid source or destination coordinates.");
                    continue;
                }

                System.out.printf("Available in source bay: %.1f kg. Enter weight to move (kg): ",
                        cargoKg[srcS][srcB]);
                double moveKg = scanner.nextDouble();

                if (moveKg <= 0 || moveKg > cargoKg[srcS][srcB]) {
                    System.out.println("Invalid transfer weight.");
                    continue;
                }

                double dstRoom = maxSectionWeight[dstS] - getSectionWeight(cargoKg, dstS);
                if (srcS != dstS && moveKg > dstRoom) {
                    System.out.printf("Destination %s only has %.1f kg of capacity left!\n",
                            sections[dstS], dstRoom);
                } else {
                    cargoKg[srcS][srcB] -= moveKg;
                    cargoKg[dstS][dstB] += moveKg;
                    System.out.printf("Moved %.1f kg from %s (%s) to %s (%s).\n",
                            moveKg, sections[srcS], bays[srcB], sections[dstS], bays[dstB]);
                }

            } else if (choice == 4) {
                runWeightAndBalanceAudit(sections, maxSectionWeight, momentArmMeters,
                        cargoKg, minSafeCgMeters, maxSafeCgMeters);

            } else if (choice == 5) {
                System.out.println("Closing Cargo Loadmaster Tool. Clear skies!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    public static boolean isValidBay(int s, int b, int numSections, int numBays) {
        return s >= 0 && s < numSections && b >= 0 && b < numBays;
    }

    public static double getSectionWeight(double[][] grid, int secRow) {
        double sum = 0;
        for (int b = 0; b < grid[secRow].length; b++) {
            sum += grid[secRow][b];
        }
        return sum;
    }

    // Displays the 2D hold-section by cargo-bay weight grid with per-section capacity totals
    public static void printCargoGrid(String[] sections, String[] bays, double[][] grid, double[] maxCap) {
        System.out.println("\n---------------------------------------------------------------------------------------");
        System.out.printf("ID | %-14s | %-10s | %-10s | %-10s | %-22s\n",
                "Hold Section", bays[0], bays[1], bays[2], "Section Load / Max");
        System.out.println("---------------------------------------------------------------------------------------");

        double grandTotal = 0;
        for (int s = 0; s < sections.length; s++) {
            double secSum = 0;
            System.out.printf("%-2d | %-14s | ", (s + 1), sections[s]);
            for (int b = 0; b < bays.length; b++) {
                System.out.printf("%7.0f kg | ", grid[s][b]);
                secSum += grid[s][b];
            }
            grandTotal += secSum;
            String flag = (secSum > maxCap[s]) ? "!" : " ";
            System.out.printf("%7.0f / %-7.0f kg%s\n", secSum, maxCap[s], flag);
        }

        System.out.println("---------------------------------------------------------------------------------------");
        System.out.printf("Total Payload Loaded: %,.1f kg\n", grandTotal);
        System.out.println("---------------------------------------------------------------------------------------");
    }

    // Computes total payload moment (weight * arm) to determine Center-of-Gravity (CG) position
    public static void runWeightAndBalanceAudit(String[] sections, double[] maxCap, double[] arms,
                                                double[][] grid, double minCg, double maxCg) {
        System.out.println("\n=== LOADMASTER WEIGHT & CENTER-OF-GRAVITY AUDIT ===");
        double totalWeight = 0;
        double totalMoment = 0;

        for (int s = 0; s < sections.length; s++) {
            double secWt = getSectionWeight(grid, s);
            double secMoment = secWt * arms[s];
            totalWeight += secWt;
            totalMoment += secMoment;

            System.out.printf("• %-14s: %6.1f / %6.1f kg (Arm: %+5.1f m | Moment: %+9.1f kg·m)\n",
                    sections[s], secWt, maxCap[s], arms[s], secMoment);
        }

        System.out.println("-------------------------------------------------------------------------");
        if (totalWeight == 0) {
            System.out.println("Aircraft hold is empty — no cargo CG moment to evaluate.");
            return;
        }

        double cgMeters = totalMoment / totalWeight;
        System.out.printf("Total Cargo Weight: %.1f kg | Center of Gravity (CG): %+.2f m\n",
                totalWeight, cgMeters);

        if (cgMeters < minCg) {
            System.out.printf("NOSE-HEAVY / FORWARD CG ALERT: %.2f m is ahead of %.2f m limit! Shift cargo aft.\n",
                    cgMeters, minCg);
        } else if (cgMeters > maxCg) {
            System.out.printf("TAIL-HEAVY / AFT CG ALERT: %.2f m is behind +%.2f m limit! Shift cargo forward.\n",
                    cgMeters, maxCg);
        } else {
            System.out.printf("SAFE TRIM: CG (%+.2f m) is within safe flight envelope [%+.2f m, %+.2f m].\n",
                    cgMeters, minCg, maxCg);
        }
    }
}
