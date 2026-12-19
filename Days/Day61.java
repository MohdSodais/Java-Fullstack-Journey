package Days;

import java.util.Scanner;

public class Day61 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for medications, reorder points (units), target par levels, and unit costs (₹)
        String[] medications = {
                "Amoxicillin 500mg",
                "Epinephrine Inj",
                "Insulin Glargine",
                "Normal Saline 500mL",
                "Morphine Sulfate"
        };
        int[] reorderPoint = {120, 40, 35, 180, 25};
        int[] targetParLevel = {300, 100, 90, 450, 60};
        double[] unitCost = {8.5, 95.0, 420.0, 55.0, 140.0};

        String[] locations = {"Main Vault", "ICU Cart", "ER Cabinet", "Ward 3B"};

        // 2D Array: rows = medications (5), columns = dispensary locations (4)
        int[][] stockUnits = new int[medications.length][locations.length];

        // Pre-populate realistic hospital pharmacy counts
        stockUnits[0] = new int[]{80, 12, 18, 15};  // 125 total (above 120 ROP, tight)
        stockUnits[1] = new int[]{10, 8,  10, 2};   // 30 total  (BELOW 40 ROP -> Reorder!)
        stockUnits[2] = new int[]{25, 6,  4,  10};  // 45 total  (above 35 ROP)
        stockUnits[3] = new int[]{70, 25, 40, 20};  // 155 total (BELOW 180 ROP -> Reorder!)
        stockUnits[4] = new int[]{8,  5,  4,  2};   // 19 total  (BELOW 25 ROP -> Reorder!)

        boolean running = true;
        System.out.println("=== HOSPITAL PHARMACY MEDICATION STOCK & REORDER TRACKER ===");

        while (running) {
            printStockMatrix(medications, reorderPoint, locations, stockUnits);

            System.out.println("\n1. Dispense Medication from a Ward / Cabinet");
            System.out.println("2. Receive Supplier Shipment into Main Vault");
            System.out.println("3. Transfer Stock from Main Vault to a Ward");
            System.out.println("4. Run Reorder-Point (ROP) & Purchase Order Audit");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Medication (1-" + medications.length + "): ");
                int medIdx = scanner.nextInt() - 1;
                System.out.print("Select Location (1=Vault, 2=ICU, 3=ER, 4=Ward 3B): ");
                int locIdx = scanner.nextInt() - 1;

                if (!isValidCell(medIdx, locIdx, medications.length, locations.length)) {
                    System.out.println("Invalid medication or location.");
                    continue;
                }

                System.out.printf("Available in %s: %d units. Enter units to dispense: ",
                        locations[locIdx], stockUnits[medIdx][locIdx]);
                int qty = scanner.nextInt();

                if (qty <= 0 || qty > stockUnits[medIdx][locIdx]) {
                    System.out.println("Invalid dispense quantity.");
                } else {
                    stockUnits[medIdx][locIdx] -= qty;
                    int newTotal = getRowTotal(stockUnits[medIdx]);
                    System.out.printf("Dispensed %d x %s from %s (Total left: %d / ROP: %d).\n",
                            qty, medications[medIdx], locations[locIdx],
                            newTotal, reorderPoint[medIdx]);
                    if (newTotal <= reorderPoint[medIdx]) {
                        System.out.println("ALERT: Stock is now at or below Reorder Point!");
                    }
                }

            } else if (choice == 2) {
                System.out.print("Select Medication to restock in Main Vault (1-" + medications.length + "): ");
                int medIdx = scanner.nextInt() - 1;

                if (medIdx < 0 || medIdx >= medications.length) {
                    System.out.println("Invalid medication number.");
                    continue;
                }

                System.out.print("Enter received units: ");
                int qty = scanner.nextInt();

                if (qty <= 0) {
                    System.out.println("Shipment quantity must be greater than 0.");
                } else {
                    stockUnits[medIdx][0] += qty;
                    double batchCost = qty * unitCost[medIdx];
                    System.out.printf("Added %d x %s to Main Vault (Batch cost: ₹%,.2f).\n",
                            qty, medications[medIdx], batchCost);
                }

            } else if (choice == 3) {
                System.out.print("Select Medication (1-" + medications.length + "): ");
                int medIdx = scanner.nextInt() - 1;
                System.out.print("Target Ward/Cabinet (2=ICU, 3=ER, 4=Ward 3B): ");
                int dstLoc = scanner.nextInt() - 1;

                if (medIdx < 0 || medIdx >= medications.length || dstLoc < 1 || dstLoc >= locations.length) {
                    System.out.println("Invalid medication or destination ward.");
                    continue;
                }

                System.out.printf("Main Vault balance: %d. Enter units to transfer: ", stockUnits[medIdx][0]);
                int qty = scanner.nextInt();

                if (qty <= 0 || qty > stockUnits[medIdx][0]) {
                    System.out.println("Insufficient Vault stock or invalid quantity.");
                } else {
                    stockUnits[medIdx][0] -= qty;
                    stockUnits[medIdx][dstLoc] += qty;
                    System.out.printf("Transferred %d x %s: Vault -> %s.\n",
                            qty, medications[medIdx], locations[dstLoc]);
                }

            } else if (choice == 4) {
                runReorderAudit(medications, reorderPoint, targetParLevel, unitCost, stockUnits);

            } else if (choice == 5) {
                System.out.println("Closing Pharmacy Inventory Tracker. Controlled-drug logs saved!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    public static boolean isValidCell(int r, int c, int rows, int cols) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    public static int getRowTotal(int[] row) {
        int sum = 0;
        for (int val : row) {
            sum += val;
        }
        return sum;
    }

    // Displays the 2D medication-by-location stock grid alongside totals and ROP flags
    public static void printStockMatrix(String[] meds, int[] rop, String[] locs, int[][] stock) {
        System.out.println("\n----------------------------------------------------------------------------------------------------");
        System.out.printf("ID | %-20s | %-10s | %-8s | %-10s | %-7s | %-12s\n",
                "Medication", locs[0], locs[1], locs[2], locs[3], "Total / ROP");
        System.out.println("----------------------------------------------------------------------------------------------------");

        for (int r = 0; r < meds.length; r++) {
            int total = getRowTotal(stock[r]);
            String flag = (total <= rop[r]) ? "!" : " ";
            System.out.printf("%-2d | %-20s | %-10d | %-8d | %-10d | %-7d | %4d/%-4d%s\n",
                    (r + 1), meds[r], stock[r][0], stock[r][1], stock[r][2], stock[r][3],
                    total, rop[r], flag);
        }
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.println("! = At or below Reorder Point (Purchase Order Required)");
    }

    // Computes suggested restock quantities up to targetParLevel[] and total inventory valuation
    public static void runReorderAudit(String[] meds, int[] rop, int[] parLevel,
                                       double[] costs, int[][] stock) {
        System.out.println("\n=== REORDER-POINT (ROP) & VALUATION AUDIT ===");
        double totalInventoryValue = 0.0;
        double estimatedPoSpend = 0.0;
        int reorderCount = 0;

        for (int r = 0; r < meds.length; r++) {
            int total = getRowTotal(stock[r]);
            double value = total * costs[r];
            totalInventoryValue += value;

            if (total <= rop[r]) {
                int orderQty = Math.max(0, parLevel[r] - total);
                double poCost = orderQty * costs[r];
                estimatedPoSpend += poCost;
                reorderCount++;
                System.out.printf("REORDER: %-20s | Stock: %3d (ROP: %3d) | Order +%3d units to Par (%3d) | Est. ₹%,8.2f\n",
                        meds[r], total, rop[r], orderQty, parLevel[r], poCost);
            } else {
                System.out.printf("OK     : %-20s | Stock: %3d (ROP: %3d) | Valuation: ₹%,9.2f\n",
                        meds[r], total, rop[r], value);
            }
        }

        System.out.println("-----------------------------------------------------------------------------------------------");
        System.out.printf("Current Stock Valuation: ₹%,.2f | Medications to Reorder: %d | Est. PO Spend: ₹%,.2f\n",
                totalInventoryValue, reorderCount, estimatedPoSpend);
    }
}
