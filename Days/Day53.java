package Days;

import java.util.Scanner;

public class Day53 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for regional ATM locations
        String[] atmLocations = {
                "MG Road Branch",
                "Indiranagar Metro",
                "Koramangala 4th Blk",
                "Whitefield IT Park"
        };

        // Parallel 1D arrays for cassette denominations (sorted highest to lowest for greedy dispensing)
        int[] denominations = {2000, 500, 200, 100};
        int maxNotesPerCassette = 200; // Physical note limit per cassette slot
        int lowNoteThreshold = 25;     // Triggers cash-van dispatch alert when notes drop below 25

        // 2D Array: rows = ATMs (4), columns = denomination cassettes (4)
        int[][] cassettes = new int[atmLocations.length][denominations.length];

        // Pre-populate initial note counts inside each ATM cassette
        cassettes[0] = new int[]{40, 120, 90, 150};  // MG Road Branch
        cassettes[1] = new int[]{15, 18, 60, 80};    // Indiranagar Metro (Low ₹2000 & ₹500!)
        cassettes[2] = new int[]{50, 140, 110, 130}; // Koramangala
        cassettes[3] = new int[]{10, 85, 20, 45};    // Whitefield (Low ₹2000 & ₹200!)

        boolean running = true;
        System.out.println("=== MULTI-ATM NETWORK CASSETTE & REFILL TRACKER ===");
        System.out.println("Cassette Max Capacity: " + maxNotesPerCassette + " notes | Refill Alert: < " + lowNoteThreshold + " notes\n");

        while (running) {
            printNetworkMatrix(atmLocations, denominations, cassettes, lowNoteThreshold);

            System.out.println("\n1. Simulate Customer Cash Withdrawal (Greedy Note Dispensing)");
            System.out.println("2. Dispatch Cash Van to Refill a Specific Cassette");
            System.out.println("3. Auto-Top-Up All Low Cassettes Across Network");
            System.out.println("4. Run Low-Cash & Denomination Depletion Audit");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select ATM (1-" + atmLocations.length + "): ");
                int atmIdx = scanner.nextInt() - 1;

                if (atmIdx < 0 || atmIdx >= atmLocations.length) {
                    System.out.println("Invalid ATM selection.");
                    continue;
                }

                System.out.print("Enter withdrawal amount (₹, multiples of 100): ");
                int amount = scanner.nextInt();

                if (amount <= 0 || amount % 100 != 0) {
                    System.out.println("Invalid amount! Enter a positive multiple of ₹100.");
                    continue;
                }

                processWithdrawal(atmLocations[atmIdx], denominations, cassettes[atmIdx], amount);

            } else if (choice == 2) {
                System.out.print("Select ATM to refill (1-" + atmLocations.length + "): ");
                int atmIdx = scanner.nextInt() - 1;
                System.out.print("Select Cassette (1=₹2000, 2=₹500, 3=₹200, 4=₹100): ");
                int cassIdx = scanner.nextInt() - 1;

                if (atmIdx < 0 || atmIdx >= atmLocations.length || cassIdx < 0 || cassIdx >= denominations.length) {
                    System.out.println("Invalid ATM or cassette number.");
                    continue;
                }

                int spaceLeft = maxNotesPerCassette - cassettes[atmIdx][cassIdx];
                if (spaceLeft == 0) {
                    System.out.println("That cassette is already completely full (" + maxNotesPerCassette + " notes).");
                    continue;
                }

                System.out.printf("Current notes: %d/%d (Room for %d). Enter notes to load: ",
                        cassettes[atmIdx][cassIdx], maxNotesPerCassette, spaceLeft);
                int notesToAdd = scanner.nextInt();

                if (notesToAdd <= 0 || notesToAdd > spaceLeft) {
                    System.out.println("Note count must be between 1 and " + spaceLeft + ".");
                } else {
                    cassettes[atmIdx][cassIdx] += notesToAdd;
                    System.out.printf("Loaded %d x ₹%d notes into %s (New count: %d/%d).\n",
                            notesToAdd, denominations[cassIdx], atmLocations[atmIdx],
                            cassettes[atmIdx][cassIdx], maxNotesPerCassette);
                }

            } else if (choice == 3) {
                int cassettesRefilled = 0;
                long totalCashLoaded = 0;

                for (int r = 0; r < atmLocations.length; r++) {
                    for (int c = 0; c < denominations.length; c++) {
                        if (cassettes[r][c] < lowNoteThreshold) {
                            int added = maxNotesPerCassette - cassettes[r][c];
                            cassettes[r][c] = maxNotesPerCassette;
                            totalCashLoaded += (long) added * denominations[c];
                            cassettesRefilled++;
                        }
                    }
                }

                if (cassettesRefilled > 0) {
                    System.out.printf("🚐 Network Replenishment Complete: Topped up %d low cassette(s) with ₹%,d.\n",
                            cassettesRefilled, totalCashLoaded);
                } else {
                    System.out.println("No cassettes were below the " + lowNoteThreshold + "-note alert threshold.");
                }

            } else if (choice == 4) {
                runNetworkAudit(atmLocations, denominations, cassettes, lowNoteThreshold);

            } else if (choice == 5) {
                System.out.println("Closing ATM Network Monitor. Vault logs secured!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Two-phase greedy dispensing: calculates note breakdown first, commits only if exact change exists
    public static void processWithdrawal(String atmName, int[] denoms, int[] atmRow, int amount) {
        int[] notesToDispense = new int[denoms.length];
        int remaining = amount;

        // Phase 1: Dry-run calculation using available notes in each cassette
        for (int c = 0; c < denoms.length; c++) {
            int needed = remaining / denoms[c];
            int used = Math.min(needed, atmRow[c]);
            notesToDispense[c] = used;
            remaining -= used * denoms[c];
        }

        // Phase 2: Commit transaction only if exact requested amount can be fulfilled
        if (remaining > 0) {
            System.out.printf("TRANSACTION DECLINED at %s: Insufficient exact denominations for ₹%d.\n",
                    atmName, amount);
            return;
        }

        System.out.printf("Dispensing ₹%d from %s:\n", amount, atmName);
        for (int c = 0; c < denoms.length; c++) {
            if (notesToDispense[c] > 0) {
                atmRow[c] -= notesToDispense[c];
                System.out.printf("   • ₹%-4d x %d note(s)\n", denoms[c], notesToDispense[c]);
            }
        }
    }

    // Renders the 2D ATM-by-denomination note matrix and total cash balance per kiosk
    public static void printNetworkMatrix(String[] atms, int[] denoms, int[][] cassettes, int alertLimit) {
        System.out.println("\n-------------------------------------------------------------------------------------------------");
        System.out.printf("ID | %-20s | %-10s | %-10s | %-10s | %-10s | %-15s\n",
                "ATM Location", "₹2000", "₹500", "₹200", "₹100", "Total Cash");
        System.out.println("-------------------------------------------------------------------------------------------------");

        long networkTotalCash = 0;

        for (int r = 0; r < atms.length; r++) {
            long atmCash = 0;
            System.out.printf("%-2d | %-20s | ", (r + 1), atms[r]);
            for (int c = 0; c < denoms.length; c++) {
                int notes = cassettes[r][c];
                atmCash += (long) notes * denoms[c];
                String flag = (notes < alertLimit) ? "!" : " ";
                System.out.printf("%3d notes%s | ", notes, flag);
            }
            networkTotalCash += atmCash;
            System.out.printf("₹%,13d\n", atmCash);
        }

        System.out.println("-------------------------------------------------------------------------------------------------");
        System.out.printf("Total Cash Across All ATMs: ₹%,d   (! = Below %d notes — Refill Needed)\n",
                networkTotalCash, alertLimit);
        System.out.println("-------------------------------------------------------------------------------------------------");
    }

    // Audits every cell for low-note alerts and aggregates network-wide note inventory per denomination
    public static void runNetworkAudit(String[] atms, int[] denoms, int[][] cassettes, int alertLimit) {
        System.out.println("\n=== ATM NETWORK REFILL & DENOMINATION AUDIT ===");
        int alertCount = 0;

        for (int r = 0; r < atms.length; r++) {
            for (int c = 0; c < denoms.length; c++) {
                if (cassettes[r][c] < alertLimit) {
                    System.out.printf("🚨 LOW CASSETTE: %-20s — ₹%-4d has only %d note(s) left!\n",
                            atms[r], denoms[c], cassettes[r][c]);
                    alertCount++;
                }
            }
        }

        if (alertCount == 0) {
            System.out.println("All cassettes across the network are healthy.");
        }

        System.out.println("\n--- Network-Wide Note Inventory by Denomination ---");
        for (int c = 0; c < denoms.length; c++) {
            int totalNotes = 0;
            for (int r = 0; r < atms.length; r++) {
                totalNotes += cassettes[r][c];
            }
            long value = (long) totalNotes * denoms[c];
            System.out.printf("• ₹%-4d notes: %4d notes across network (Value: ₹%,d)\n",
                    denoms[c], totalNotes, value);
        }
    }
}