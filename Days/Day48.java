package Days;

import java.util.Scanner;

public class Day48 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String[] wardNames = {"ICU Ward", "General Med", "Surgical Ward"};
        int numWards = wardNames.length;
        int bedsPerWard = 4;

        // 2D Arrays: rows = wards (0 to 2), columns = beds (0 to 3)
        String[][] patientNames = new String[numWards][bedsPerWard];
        int[][] triageLevels = new int[numWards][bedsPerWard]; // 0 = Empty, 1 = Critical, 2 = Moderate, 3 = Stable

        // Pre-populate sample admissions
        patientNames[0][0] = "K. Sharma";  triageLevels[0][0] = 1;
        patientNames[0][2] = "R. Verma";   triageLevels[0][2] = 1;
        patientNames[1][0] = "A. Nair";    triageLevels[1][0] = 3;
        patientNames[1][1] = "S. Iyer";    triageLevels[1][1] = 2;
        patientNames[2][1] = "M. Rao";     triageLevels[2][1] = 2;

        boolean running = true;
        System.out.println("=== HOSPITAL WARD BED & TRIAGE TRACKER ===");

        while (running) {
            printWardMap(wardNames, patientNames, triageLevels);

            System.out.println("\n1. Admit Patient (Auto-Assign First Open Bed in Ward)");
            System.out.println("2. Transfer Patient Between Beds");
            System.out.println("3. Update Patient Triage Priority");
            System.out.println("4. Discharge Patient");
            System.out.println("5. View Critical Triage & Ward Occupancy Report");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            if (choice == 1) {
                System.out.print("Select Ward (1=ICU, 2=General Med, 3=Surgical): ");
                int wardIdx = scanner.nextInt() - 1;
                scanner.nextLine();

                if (wardIdx < 0 || wardIdx >= numWards) {
                    System.out.println(" Invalid ward number.");
                    continue;
                }

                // Scan the selected ward row for the first vacant bed
                int openBed = -1;
                for (int b = 0; b < bedsPerWard; b++) {
                    if (patientNames[wardIdx][b] == null) {
                        openBed = b;
                        break;
                    }
                }

                if (openBed == -1) {
                    System.out.println(wardNames[wardIdx] + " is completely full!");
                    continue;
                }

                System.out.print("Enter Patient Name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Enter Triage Level (1=Critical, 2=Moderate, 3=Stable): ");
                int triage = scanner.nextInt();

                if (triage < 1 || triage > 3) {
                    System.out.println("Triage level must be 1, 2, or 3.");
                    continue;
                }

                patientNames[wardIdx][openBed] = name;
                triageLevels[wardIdx][openBed] = triage;
                System.out.printf("Admitted %s (Triage P%d) to %s, Bed %d.\n",
                        name, triage, wardNames[wardIdx], (openBed + 1));

            } else if (choice == 2) {
                System.out.print("Source Ward (1-" + numWards + ") and Bed (1-" + bedsPerWard + "): ");
                int srcW = scanner.nextInt() - 1;
                int srcB = scanner.nextInt() - 1;
                System.out.print("Destination Ward (1-" + numWards + ") and Bed (1-" + bedsPerWard + "): ");
                int dstW = scanner.nextInt() - 1;
                int dstB = scanner.nextInt() - 1;

                if (!isValidBed(srcW, srcB, numWards, bedsPerWard) ||
                        !isValidBed(dstW, dstB, numWards, bedsPerWard)) {
                    System.out.println("Invalid ward or bed coordinates.");
                } else if (patientNames[srcW][srcB] == null) {
                    System.out.println("Source bed is empty — no patient to transfer.");
                } else if (patientNames[dstW][dstB] != null) {
                    System.out.println("Destination bed is already occupied by " + patientNames[dstW][dstB] + ".");
                } else {
                    patientNames[dstW][dstB] = patientNames[srcW][srcB];
                    triageLevels[dstW][dstB] = triageLevels[srcW][srcB];
                    patientNames[srcW][srcB] = null;
                    triageLevels[srcW][srcB] = 0;
                    System.out.printf("Transferred %s to %s, Bed %d.\n",
                            patientNames[dstW][dstB], wardNames[dstW], (dstB + 1));
                }

            } else if (choice == 3) {
                System.out.print("Enter Ward (1-" + numWards + ") and Bed (1-" + bedsPerWard + "): ");
                int w = scanner.nextInt() - 1;
                int b = scanner.nextInt() - 1;

                if (isValidBed(w, b, numWards, bedsPerWard) && patientNames[w][b] != null) {
                    System.out.print("Enter new Triage Level (1=Critical, 2=Moderate, 3=Stable): ");
                    int newLevel = scanner.nextInt();
                    if (newLevel >= 1 && newLevel <= 3) {
                        triageLevels[w][b] = newLevel;
                        System.out.println("Updated " + patientNames[w][b] + " to Triage P" + newLevel + ".");
                    } else {
                        System.out.println("Invalid triage level.");
                    }
                } else {
                    System.out.println("Invalid or empty bed.");
                }

            } else if (choice == 4) {
                System.out.print("Enter Ward (1-" + numWards + ") and Bed (1-" + bedsPerWard + ") to discharge: ");
                int w = scanner.nextInt() - 1;
                int b = scanner.nextInt() - 1;

                if (isValidBed(w, b, numWards, bedsPerWard) && patientNames[w][b] != null) {
                    System.out.println("Discharged " + patientNames[w][b] + " from " + wardNames[w] + ", Bed " + (b + 1) + ".");
                    patientNames[w][b] = null;
                    triageLevels[w][b] = 0;
                } else {
                    System.out.println("Invalid or already empty bed.");
                }

            } else if (choice == 5) {
                printTriageSummary(wardNames, patientNames, triageLevels);

            } else if (choice == 6) {
                System.out.println("Closing Hospital Ward Tracker. Shift logged!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 6.");
            }
        }

        scanner.close();
    }

    public static boolean isValidBed(int w, int b, int numWards, int bedsPerWard) {
        return w >= 0 && w < numWards && b >= 0 && b < bedsPerWard;
    }

    // Renders the 2D ward-by-bed grid with triage tags
    public static void printWardMap(String[] wards, String[][] names, int[][] triage) {
        System.out.println("\n----------------------------------------------------------------------------------");
        System.out.println("Ward          | Bed 1           | Bed 2           | Bed 3           | Bed 4");
        System.out.println("----------------------------------------------------------------------------------");
        for (int w = 0; w < wards.length; w++) {
            System.out.printf("%-13s | ", wards[w]);
            for (int b = 0; b < names[w].length; b++) {
                if (names[w][b] == null) {
                    System.out.print("  [Open Bed]    | ");
                } else {
                    System.out.printf("%-10s[P%d] | ", names[w][b], triage[w][b]);
                }
            }
            System.out.println();
        }
        System.out.println("----------------------------------------------------------------------------------");
    }

    // Counts patients by triage severity across the 2D grid and reports per-ward occupancy
    public static void printTriageSummary(String[] wards, String[][] names, int[][] triage) {
        int[] triageCounts = new int[4]; // Index 1=Critical, 2=Moderate, 3=Stable

        System.out.println("\n=== WARD OCCUPANCY & TRIAGE REPORT ===");
        for (int w = 0; w < wards.length; w++) {
            int occupied = 0;
            for (int b = 0; b < names[w].length; b++) {
                if (names[w][b] != null) {
                    occupied++;
                    triageCounts[triage[w][b]]++;
                }
            }
            double pct = (occupied * 100.0) / names[w].length;
            System.out.printf("%-14s: %d/%d beds occupied (%.0f%%)\n", wards[w], occupied, names[w].length, pct);
        }

        System.out.println("\n--- Active Patients by Triage Priority ---");
        System.out.println("• Critical (P1): " + triageCounts[1]);
        System.out.println("• Moderate (P2): " + triageCounts[2]);
        System.out.println("• Stable   (P3): " + triageCounts[3]);
    }
}
