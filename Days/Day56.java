package Days;

import java.util.Scanner;

public class Day56 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for blood types and minimum safe emergency buffer levels (units)
        String[] bloodTypes = {"O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+"};
        int[] minSafeBuffer = {12, 20, 8, 15, 8, 15, 5, 8};

        // Shelf-life age buckets (red blood cells expire after 42 days)
        String[] ageBuckets = {"Fresh (1-14d)", "Mid (15-28d)", "Expiring (29-42d)"};

        // 2D Array: rows = 8 blood types, columns = 3 shelf-age buckets
        int[][] units = new int[bloodTypes.length][ageBuckets.length];

        // Pre-populate realistic hospital blood bank stock
        units[0] = new int[]{4, 3, 2};   // O- (9 total -> Below 12 buffer!)
        units[1] = new int[]{12, 8, 5};  // O+ (25 total)
        units[2] = new int[]{5, 4, 1};   // A- (10 total)
        units[3] = new int[]{9, 7, 4};   // A+ (20 total)
        units[4] = new int[]{3, 2, 1};   // B- (6 total -> Below 8 buffer!)
        units[5] = new int[]{10, 6, 3};  // B+ (19 total)
        units[6] = new int[]{2, 2, 2};   // AB- (6 total)
        units[7] = new int[]{6, 4, 1};   // AB+ (11 total)

        boolean running = true;
        System.out.println("=== HOSPITAL BLOOD BANK INVENTORY & EXPIRY MATRIX ===");
        System.out.println("Dispatch Rule: Strict FIFO (Oldest 'Expiring' units issued first to minimize waste).\n");

        while (running) {
            printInventoryMatrix(bloodTypes, ageBuckets, units, minSafeBuffer);

            System.out.println("\n1. Log New Donor Blood Units (Adds to Fresh Stock)");
            System.out.println("2. Dispatch Blood Units for Surgery / Transfusion (FIFO Auto-Pull)");
            System.out.println("3. Advance Cycle by 14 Days (Age Stock & Discard Expired Units)");
            System.out.println("4. Run Critical Shortage & Expiry Waste Risk Audit");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Blood Type (1=O-, 2=O+, 3=A-, 4=A+, 5=B-, 6=B+, 7=AB-, 8=AB+): ");
                int typeIdx = scanner.nextInt() - 1;

                if (typeIdx < 0 || typeIdx >= bloodTypes.length) {
                    System.out.println("Invalid blood type selection.");
                    continue;
                }

                System.out.print("Enter number of donated units collected: ");
                int donated = scanner.nextInt();

                if (donated <= 0) {
                    System.out.println("Donated unit count must be at least 1.");
                } else {
                    // New donations always enter Column 0 ("Fresh")
                    units[typeIdx][0] += donated;
                    System.out.printf("Added %d unit(s) of %s to Fresh inventory.\n",
                            donated, bloodTypes[typeIdx]);
                }

            } else if (choice == 2) {
                System.out.print("Select Blood Type needed (1-8): ");
                int typeIdx = scanner.nextInt() - 1;

                if (typeIdx < 0 || typeIdx >= bloodTypes.length) {
                    System.out.println("Invalid blood type selection.");
                    continue;
                }

                int available = getRowTotal(units[typeIdx]);
                if (available == 0) {
                    System.out.println("ZERO STOCK: No " + bloodTypes[typeIdx] + " units currently available!");
                    continue;
                }

                System.out.printf("Available %s stock: %d unit(s). Enter units needed: ",
                        bloodTypes[typeIdx], available);
                int requested = scanner.nextInt();

                if (requested <= 0 || requested > available) {
                    System.out.println("Request must be between 1 and " + available + " units.");
                } else {
                    dispatchFifo(bloodTypes[typeIdx], ageBuckets, units[typeIdx], requested);
                }

            } else if (choice == 3) {
                advanceShelfCycle(bloodTypes, units);

            } else if (choice == 4) {
                runBloodBankAudit(bloodTypes, units, minSafeBuffer);

            } else if (choice == 5) {
                System.out.println("Closing Blood Bank Inventory System. Cold-chain logs saved!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Pulls units starting from the oldest bucket (Column 2 -> Column 1 -> Column 0)
    public static void dispatchFifo(String bloodType, String[] buckets, int[] typeRow, int needed) {
        int remaining = needed;
        System.out.printf("Issuing %d unit(s) of %s via FIFO:\n", needed, bloodType);

        for (int col = buckets.length - 1; col >= 0 && remaining > 0; col--) {
            if (typeRow[col] > 0) {
                int pulled = Math.min(remaining, typeRow[col]);
                typeRow[col] -= pulled;
                remaining -= pulled;
                System.out.printf("   • Pulled %d unit(s) from %-18s\n", pulled, buckets[col]);
            }
        }
    }

    // Shifts each row right by 1 age bucket; units beyond Column 2 expire and are discarded
    public static void advanceShelfCycle(String[] bloodTypes, int[][] units) {
        int totalDiscarded = 0;
        System.out.println("\nADVANCING STORAGE BY 14 DAYS:");

        for (int r = 0; r < bloodTypes.length; r++) {
            int expired = units[r][2]; // Column 2 (29-42d) passes 42-day limit
            totalDiscarded += expired;

            // Shift columns right: Col 1 -> Col 2, Col 0 -> Col 1, Col 0 resets to 0
            units[r][2] = units[r][1];
            units[r][1] = units[r][0];
            units[r][0] = 0;

            if (expired > 0) {
                System.out.printf("    Discarded %d expired unit(s) of %s.\n", expired, bloodTypes[r]);
            }
        }

        if (totalDiscarded == 0) {
            System.out.println("Zero units expired during this 14-day cycle!");
        } else {
            System.out.println("Total bio-waste discarded: " + totalDiscarded + " unit(s).");
        }
    }

    public static int getRowTotal(int[] row) {
        int sum = 0;
        for (int val : row) {
            sum += val;
        }
        return sum;
    }

    // Displays the 2D blood-type by shelf-age matrix with buffer comparison flags
    public static void printInventoryMatrix(String[] types, String[] buckets, int[][] units, int[] buffer) {
        System.out.println("\n----------------------------------------------------------------------------------------");
        System.out.printf("ID | %-6s | %-15s | %-15s | %-18s | %-8s | %-8s\n",
                "Type", buckets[0], buckets[1], buckets[2], "Total", "Buffer");
        System.out.println("----------------------------------------------------------------------------------------");

        for (int r = 0; r < types.length; r++) {
            int total = getRowTotal(units[r]);
            String flag = (total < buffer[r]) ? "!" : " ";
            System.out.printf("%-2d | %-6s | %-15d | %-15d | %-18d | %3d%s     | %-8d\n",
                    (r + 1), types[r], units[r][0], units[r][1], units[r][2], total, flag, buffer[r]);
        }
        System.out.println("----------------------------------------------------------------------------------------");
        System.out.println("! = Total stock below minimum emergency buffer threshold");
    }

    // Identifies blood types below safe emergency buffer and units nearing expiration
    public static void runBloodBankAudit(String[] types, int[][] units, int[] buffer) {
        System.out.println("\n=== CRITICAL SHORTAGE & EXPIRY RISK AUDIT ===");
        int totalExpiringSoon = 0;

        for (int r = 0; r < types.length; r++) {
            int total = getRowTotal(units[r]);
            totalExpiringSoon += units[r][2];

            if (total < buffer[r]) {
                int deficit = buffer[r] - total;
                System.out.printf("SHORTAGE ALERT: %-4s has %2d units (Needs +%d units to reach safe buffer of %d)\n",
                        types[r], total, deficit, buffer[r]);
            }
            if (units[r][2] > 0) {
                System.out.printf(" EXPIRY WATCH  : %-4s has %2d unit(s) in the 29-42 day window — prioritize for use!\n",
                        types[r], units[r][2]);
            }
        }
        System.out.println("--------------------------------------------------------------------------");
        System.out.println("Total Units Nearing Expiration Across All Types: " + totalExpiringSoon + " unit(s)");
    }
}
