package Days;

import java.util.Scanner;

public class Day59 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for restaurant menu items and unit prices (₹)
        String[] menuItems = {
                "Masala Dosa",
                "Filter Coffee",
                "Paneer Tikka",
                "Veg Biryani",
                "Gulab Jamun"
        };
        double[] itemPrices = {90.0, 45.0, 220.0, 240.0, 80.0};

        // Parallel 1D arrays for dining tables: seating capacity and current guests seated (0 = Vacant)
        String[] tables = {"Table T1", "Table T2", "Table T3", "Table T4"};
        int[] tableCapacity = {4, 2, 6, 4};
        int[] guestsSeated = {3, 2, 0, 4}; // T3 is currently open

        // 2D Array: rows = dining tables (4), columns = menu items (5)
        // Stores quantity of each menu item ordered by each table
        int[][] orders = new int[tables.length][menuItems.length];

        // Pre-populate active orders for occupied tables
        orders[0] = new int[]{3, 3, 1, 0, 2}; // Table T1
        orders[1] = new int[]{2, 2, 0, 1, 0}; // Table T2
        orders[3] = new int[]{2, 4, 2, 2, 2}; // Table T4

        double gstRate = 0.05; // 5% restaurant GST

        boolean running = true;
        System.out.println("=== RESTAURANT DINING TABLE ORDER & BILL MATRIX ===");
        System.out.printf("Tax Rate: %.0f%% GST | 4 Dining Tables | %d Menu Items\n\n",
                gstRate * 100, menuItems.length);

        while (running) {
            printOrderMatrix(tables, guestsSeated, tableCapacity, menuItems, itemPrices, orders, gstRate);

            System.out.println("\n1. Seat Guests / Add Order Items to a Table");
            System.out.println("2. Void / Remove Quantity of an Item from a Table");
            System.out.println("3. Print Itemized Bill & Settle Table (Free Table)");
            System.out.println("4. View Kitchen Demand & Top-Selling Dish Report");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Table (1-" + tables.length + "): ");
                int tIdx = scanner.nextInt() - 1;

                if (tIdx < 0 || tIdx >= tables.length) {
                    System.out.println("Invalid table number.");
                    continue;
                }

                // If table is currently empty, seat a party first
                if (guestsSeated[tIdx] == 0) {
                    System.out.printf("%s is open (Max seats: %d). Enter guest count: ",
                            tables[tIdx], tableCapacity[tIdx]);
                    int partySize = scanner.nextInt();
                    if (partySize <= 0 || partySize > tableCapacity[tIdx]) {
                        System.out.println("Guest count must be between 1 and " + tableCapacity[tIdx] + ".");
                        continue;
                    }
                    guestsSeated[tIdx] = partySize;
                    System.out.printf("🪑 Seated %d guest(s) at %s.\n", partySize, tables[tIdx]);
                }

                printMenuList(menuItems, itemPrices);
                System.out.print("Select Menu Item (1-" + menuItems.length + "): ");
                int itemIdx = scanner.nextInt() - 1;
                System.out.print("Enter quantity to add: ");
                int qty = scanner.nextInt();

                if (itemIdx < 0 || itemIdx >= menuItems.length || qty <= 0) {
                    System.out.println("Invalid menu item or quantity.");
                } else {
                    orders[tIdx][itemIdx] += qty;
                    System.out.printf("Added %d x %s to %s (Subtotal now: ₹%.2f).\n",
                            qty, menuItems[itemIdx], tables[tIdx],
                            calculateTableSubtotal(orders[tIdx], itemPrices));
                }

            } else if (choice == 2) {
                System.out.print("Select Table (1-" + tables.length + "): ");
                int tIdx = scanner.nextInt() - 1;

                if (tIdx < 0 || tIdx >= tables.length || guestsSeated[tIdx] == 0) {
                    System.out.println("Invalid or vacant table.");
                    continue;
                }

                printMenuList(menuItems, itemPrices);
                System.out.print("Select Menu Item to remove from (1-" + menuItems.length + "): ");
                int itemIdx = scanner.nextInt() - 1;

                if (itemIdx < 0 || itemIdx >= menuItems.length || orders[tIdx][itemIdx] == 0) {
                    System.out.println("Invalid item or none ordered at this table.");
                    continue;
                }

                System.out.printf("Currently ordered: %d. Enter quantity to void: ", orders[tIdx][itemIdx]);
                int voidQty = scanner.nextInt();

                if (voidQty <= 0 || voidQty > orders[tIdx][itemIdx]) {
                    System.out.println("Void quantity must be between 1 and " + orders[tIdx][itemIdx] + ".");
                } else {
                    orders[tIdx][itemIdx] -= voidQty;
                    System.out.printf("Voided %d x %s from %s.\n",
                            voidQty, menuItems[itemIdx], tables[tIdx]);
                }

            } else if (choice == 3) {
                System.out.print("Select Table to bill & settle (1-" + tables.length + "): ");
                int tIdx = scanner.nextInt() - 1;

                if (tIdx < 0 || tIdx >= tables.length || guestsSeated[tIdx] == 0) {
                    System.out.println("Table is already vacant or invalid.");
                    continue;
                }

                settleTableBill(tables[tIdx], guestsSeated[tIdx], menuItems, itemPrices, orders[tIdx], gstRate);

                // Reset table row and seat count for next guests
                for (int c = 0; c < menuItems.length; c++) {
                    orders[tIdx][c] = 0;
                }
                guestsSeated[tIdx] = 0;
                System.out.println("Table cleared and ready for new guests.");

            } else if (choice == 4) {
                printKitchenDemandReport(menuItems, itemPrices, orders);

            } else if (choice == 5) {
                System.out.println("Closing Restaurant POS Matrix. Shift settled!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    public static void printMenuList(String[] items, double[] prices) {
        System.out.println("\n--- MENU ---");
        for (int i = 0; i < items.length; i++) {
            System.out.printf("  %d. %-16s — ₹%.2f\n", (i + 1), items[i], prices[i]);
        }
    }

    // Computes subtotal for a single table row by multiplying item quantities by parallel unit prices
    public static double calculateTableSubtotal(int[] tableRow, double[] prices) {
        double subtotal = 0;
        for (int c = 0; c < tableRow.length; c++) {
            subtotal += tableRow[c] * prices[c];
        }
        return subtotal;
    }

    // Renders the 2D table-by-item quantity matrix with live grand totals (including GST)
    public static void printOrderMatrix(String[] tables, int[] seated, int[] cap,
                                        String[] items, double[] prices, int[][] orders, double gst) {
        System.out.println("\n----------------------------------------------------------------------------------------------------");
        System.out.printf("ID | %-8s | %-7s | %-11s | %-13s | %-12s | %-11s | %-11s | %-10s\n",
                "Table", "Guests", items[0], items[1], items[2], items[3], items[4], "Total (w/GST)");
        System.out.println("----------------------------------------------------------------------------------------------------");

        double activeRevenue = 0;
        int totalSeatedGuests = 0;

        for (int r = 0; r < tables.length; r++) {
            totalSeatedGuests += seated[r];
            double subtotal = calculateTableSubtotal(orders[r], prices);
            double grandTotal = subtotal * (1.0 + gst);
            activeRevenue += grandTotal;

            String guestTag = (seated[r] == 0) ? "Open" : (seated[r] + "/" + cap[r]);
            System.out.printf("%-2d | %-8s | %-7s | ", (r + 1), tables[r], guestTag);

            for (int c = 0; c < items.length; c++) {
                System.out.printf("%-11d | ", orders[r][c]);
            }
            System.out.printf("₹%8.2f\n", grandTotal);
        }

        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.printf("Active Guests Seated: %d | Open Revenue on Floor (incl. %.0f%% GST): ₹%,.2f\n",
                totalSeatedGuests, gst * 100, activeRevenue);
        System.out.println("----------------------------------------------------------------------------------------------------");
    }

    // Prints itemized receipt for one table and computes subtotal, GST, and per-guest average
    public static void settleTableBill(String tableName, int guests, String[] items,
                                       double[] prices, int[] tableRow, double gst) {
        System.out.println("\n================ ITEMIZED BILL: " + tableName + " ================");
        double subtotal = 0;
        boolean hasItems = false;

        for (int c = 0; c < items.length; c++) {
            if (tableRow[c] > 0) {
                double lineTotal = tableRow[c] * prices[c];
                subtotal += lineTotal;
                hasItems = true;
                System.out.printf("  %-16s x %2d @ ₹%6.2f = ₹%7.2f\n",
                        items[c], tableRow[c], prices[c], lineTotal);
            }
        }

        if (!hasItems) {
            System.out.println("  (No food/beverage items ordered)");
        }

        double gstAmount = subtotal * gst;
        double finalBill = subtotal + gstAmount;
        double perGuest = (guests > 0) ? (finalBill / guests) : 0.0;

        System.out.println("------------------------------------------------------");
        System.out.printf("  Subtotal        : ₹%8.2f\n", subtotal);
        System.out.printf("  GST (%.0f%%)       : ₹%8.2f\n", gst * 100, gstAmount);
        System.out.printf("  GRAND TOTAL     : ₹%8.2f  (Avg ₹%.2f / guest)\n", finalBill, perGuest);
        System.out.println("======================================================");
    }

    // Sums each menu column across all tables to show kitchen order volume and dish revenue
    public static void printKitchenDemandReport(String[] items, double[] prices, int[][] orders) {
        System.out.println("\n=== KITCHEN ORDER DEMAND & DISH REVENUE REPORT ===");
        int topDishIdx = 0;
        int maxUnitsSold = -1;

        for (int c = 0; c < items.length; c++) {
            int totalQty = 0;
            for (int r = 0; r < orders.length; r++) {
                totalQty += orders[r][c];
            }
            double dishSales = totalQty * prices[c];

            if (totalQty > maxUnitsSold) {
                maxUnitsSold = totalQty;
                topDishIdx = c;
            }

            System.out.printf("• %-16s: %2d portion(s) active | Sales Value: ₹%7.2f\n",
                    items[c], totalQty, dishSales);
        }

        System.out.println("--------------------------------------------------------");
        System.out.printf("Most Ordered Item Right Now: %s (%d portion(s))\n",
                items[topDishIdx], maxUnitsSold);
    }
}

