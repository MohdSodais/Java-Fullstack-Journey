package Days;

import java.util.Scanner;

public class Day62 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for hotel floors, target turnaround SLA (min), and VIP/rush inspection bonus (₹)
        String[] floors = {"Floor 1 (Standard)", "Floor 2 (Deluxe)", "Floor 3 (Executive)", "Floor 4 (Suites)"};
        int[] targetTurnaroundMin = {35, 40, 45, 60};
        double[] rushBonusInr = {150.0, 200.0, 300.0, 500.0};

        int roomsPerFloor = 4;

        // 2D Array: rows = floors (4), columns = rooms (4)
        // Status codes: 0 = Vacant Dirty, 1 = Cleaning in Progress, 2 = Inspected Ready, 3 = Occupied
        int[][] roomStatus = new int[floors.length][roomsPerFloor];
        // Elapsed minutes since checkout/task start (for dirty/cleaning rooms)
        int[][] elapsedMin = new int[floors.length][roomsPerFloor];
        // Assigned attendant code (e.g., "HK-01", or "-" when unassigned)
        String[][] assignedAttendant = new String[floors.length][roomsPerFloor];

        // Initialize defaults
        for (int r = 0; r < floors.length; r++) {
            for (int c = 0; c < roomsPerFloor; c++) {
                assignedAttendant[r][c] = "-";
            }
        }

        // Pre-populate realistic mid-morning housekeeping board
        roomStatus[0] = new int[]{2, 0, 1, 3};
        elapsedMin[0] = new int[]{0, 42, 22, 0}; // Room 102 is 42m dirty (>35m SLA)
        assignedAttendant[0][2] = "HK-01";

        roomStatus[1] = new int[]{0, 1, 2, 2};
        elapsedMin[1] = new int[]{55, 30, 0, 0}; // Room 201 is 55m dirty (>40m SLA)
        assignedAttendant[1][1] = "HK-02";

        roomStatus[2] = new int[]{3, 0, 0, 1};
        elapsedMin[2] = new int[]{0, 25, 48, 40}; // Room 303 dirty & 304 cleaning past 45m SLA
        assignedAttendant[2][3] = "HK-03";

        roomStatus[3] = new int[]{2, 0, 3, 1};
        elapsedMin[3] = new int[]{0, 75, 0, 50}; // Suite 402 overdue dirty
        assignedAttendant[3][3] = "HK-04";

        double accruedRushBonuses = 0.0;
        boolean running = true;

        System.out.println("=== HOTEL HOUSEKEEPING & INSPECTION TURNAROUND MATRIX ===");
        System.out.println("Codes: [DIRTY] Vacant Dirty | [CLEAN] Cleaning | [READY] Inspected | [OCC] Occupied\n");

        while (running) {
            printHousekeepingGrid(floors, targetTurnaroundMin, roomStatus, elapsedMin, assignedAttendant);

            System.out.println("\n1. Assign Attendant & Start Cleaning");
            System.out.println("2. Mark Room Inspected Ready (Log Rush Bonus if Applicable)");
            System.out.println("3. Check-Out Guest (Set Vacant Dirty) or Check-In (Set Occupied)");
            System.out.println("4. Advance Shift Clock (+N Minutes for Dirty & Cleaning Rooms)");
            System.out.println("5. Run SLA Turnaround & Floor Readiness Audit");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                System.out.print("Select Floor (1-" + floors.length + "): ");
                int f = scanner.nextInt() - 1;
                System.out.print("Select Room (1-" + roomsPerFloor + "): ");
                int rm = scanner.nextInt() - 1;
                scanner.nextLine();

                if (!isValidRoom(f, rm, floors.length, roomsPerFloor)) {
                    System.out.println("Invalid floor or room number.");
                    continue;
                }
                if (roomStatus[f][rm] == 3) {
                    System.out.println("Room is currently occupied by a guest.");
                    continue;
                }

                System.out.print("Enter Attendant ID (e.g., HK-05): ");
                String attId = scanner.nextLine().trim().toUpperCase();
                if (attId.isEmpty()) {
                    System.out.println("Attendant ID cannot be blank.");
                    continue;
                }

                roomStatus[f][rm] = 1;
                assignedAttendant[f][rm] = attId;
                elapsedMin[f][rm] = 0;
                System.out.printf("Assigned %s to Floor %d Room %d (Cleaning started).\n",
                        attId, (f + 1), (rm + 1));

            } else if (choice == 2) {
                System.out.print("Select Floor (1-4): ");
                int f = scanner.nextInt() - 1;
                System.out.print("Select Room (1-4): ");
                int rm = scanner.nextInt() - 1;

                if (!isValidRoom(f, rm, floors.length, roomsPerFloor) || roomStatus[f][rm] != 1) {
                    System.out.println("Only rooms currently in Cleaning status can be marked Inspected Ready.");
                    continue;
                }

                boolean beatSla = elapsedMin[f][rm] <= targetTurnaroundMin[f];
                roomStatus[f][rm] = 2;
                elapsedMin[f][rm] = 0;
                assignedAttendant[f][rm] = "-";

                if (beatSla) {
                    accruedRushBonuses += rushBonusInr[f];
                    System.out.printf("Floor %d Room %d passed inspection within SLA! Bonus credited: ₹%.0f.\n",
                            (f + 1), (rm + 1), rushBonusInr[f]);
                } else {
                    System.out.printf("Floor %d Room %d marked Inspected Ready (missed SLA target; no bonus).\n",
                            (f + 1), (rm + 1));
                }

            } else if (choice == 3) {
                System.out.print("Select Floor (1-4): ");
                int f = scanner.nextInt() - 1;
                System.out.print("Select Room (1-4): ");
                int rm = scanner.nextInt() - 1;
                System.out.print("Action (1 = Guest Check-Out -> Dirty, 2 = Guest Check-In -> Occupied): ");
                int action = scanner.nextInt();

                if (!isValidRoom(f, rm, floors.length, roomsPerFloor)) {
                    System.out.println(" Invalid floor or room.");
                    continue;
                }

                if (action == 1) {
                    roomStatus[f][rm] = 0;
                    elapsedMin[f][rm] = 0;
                    assignedAttendant[f][rm] = "-";
                    System.out.printf("Checked out Floor %d Room %d -> Vacant Dirty.\n", (f + 1), (rm + 1));
                } else if (action == 2) {
                    if (roomStatus[f][rm] != 2) {
                        System.out.println(" Room must be Inspected Ready before guest check-in.");
                        continue;
                    }
                    roomStatus[f][rm] = 3;
                    elapsedMin[f][rm] = 0;
                    System.out.printf("Checked in guest to Floor %d Room %d -> Occupied.\n", (f + 1), (rm + 1));
                } else {
                    System.out.println("Invalid action.");
                }

            } else if (choice == 4) {
                System.out.print("Enter minutes to advance (1-240): ");
                int mins = scanner.nextInt();
                if (mins <= 0 || mins > 240) {
                    System.out.println("Minutes must be between 1 and 240.");
                    continue;
                }

                int tracked = 0;
                for (int r = 0; r < floors.length; r++) {
                    for (int c = 0; c < roomsPerFloor; c++) {
                        if (roomStatus[r][c] == 0 || roomStatus[r][c] == 1) {
                            elapsedMin[r][c] += mins;
                            tracked++;
                        }
                    }
                }
                System.out.printf("Advanced %d dirty/cleaning room timer(s) by +%d min.\n", tracked, mins);

            } else if (choice == 5) {
                runTurnaroundAudit(floors, targetTurnaroundMin, roomStatus, elapsedMin,
                        assignedAttendant, accruedRushBonuses);

            } else if (choice == 6) {
                System.out.printf("Closing Housekeeping Board. Accrued Turnaround Bonuses: ₹%,.0f\n",
                        accruedRushBonuses);
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 6.");
            }
        }

        scanner.close();
    }

    public static boolean isValidRoom(int r, int c, int floors, int rooms) {
        return r >= 0 && r < floors && c >= 0 && c < rooms;
    }

    // Displays the 2D floor-by-room housekeeping status matrix with SLA breach flags
    public static void printHousekeepingGrid(String[] floors, int[] slaMin, int[][] status,
                                             int[][] elapsed, String[][] attendants) {
        System.out.println("\n----------------------------------------------------------------------------------------------------");
        System.out.printf("%-22s | %-18s | %-18s | %-18s | %-18s\n",
                "Floor (SLA)", "Room x01", "Room x02", "Room x03", "Room x04");
        System.out.println("----------------------------------------------------------------------------------------------------");

        for (int r = 0; r < floors.length; r++) {
            String label = String.format("%s (%dm)", floors[r], slaMin[r]);
            System.out.printf("%-22s | ", truncate(label, 22));

            for (int c = 0; c < status[r].length; c++) {
                String cell;
                int st = status[r][c];
                boolean breached = (st == 0 || st == 1) && elapsed[r][c] > slaMin[r];
                String flag = breached ? "!" : "";

                if (st == 0) {
                    cell = String.format("DIRTY %dm%s", elapsed[r][c], flag);
                } else if (st == 1) {
                    cell = String.format("CLEAN %s %dm%s", attendants[r][c], elapsed[r][c], flag);
                } else if (st == 2) {
                    cell = "READY";
                } else {
                    cell = "OCCUPIED";
                }
                System.out.printf("%-18s | ", truncate(cell, 18));
            }
            System.out.println();
        }
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.println("! = Elapsed dirty/cleaning duration exceeds floor's target SLA");
    }

    public static String truncate(String s, int maxLen) {
        if (s.length() <= maxLen) return s;
        return s.substring(0, maxLen - 3) + "...";
    }

    // Audits floor readiness counts, overdue rooms, and total accrued inspection bonuses
    public static void runTurnaroundAudit(String[] floors, int[] slaMin, int[][] status,
                                          int[][] elapsed, String[][] attendants, double bonuses) {
        System.out.println("\n=== HOUSEKEEPING TURNAROUND & READINESS AUDIT ===");
        int totalReady = 0;
        int totalBreaches = 0;
        int totalRooms = floors.length * status[0].length;

        for (int r = 0; r < floors.length; r++) {
            int dirty = 0, cleaning = 0, ready = 0, occupied = 0, floorBreaches = 0;

            for (int c = 0; c < status[r].length; c++) {
                int st = status[r][c];
                if (st == 0) dirty++;
                else if (st == 1) cleaning++;
                else if (st == 2) ready++;
                else occupied++;

                if ((st == 0 || st == 1) && elapsed[r][c] > slaMin[r]) {
                    floorBreaches++;
                    String who = (st == 1) ? (" (" + attendants[r][c] + ")") : "";
                    System.out.printf("SLA BREACH: Floor %d Room %d%s — %d min vs %d min target\n",
                            (r + 1), (c + 1), who, elapsed[r][c], slaMin[r]);
                }
            }

            totalReady += ready;
            totalBreaches += floorBreaches;

            System.out.printf("• %-20s: %d Ready | %d Cleaning | %d Dirty | %d Occupied | Breaches: %d\n",
                    floors[r], ready, cleaning, dirty, occupied, floorBreaches);
        }

        System.out.println("---------------------------------------------------------------------------------");
        System.out.printf("Sellable Ready Rooms: %d/%d | Total SLA Breaches: %d | Accrued Bonuses: ₹%,.0f\n",
                totalReady, totalRooms, totalBreaches, bonuses);
    }
}
