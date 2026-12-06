package Days;

import java.util.Scanner;

public class Day49 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 5 stations create 4 travel segments (Legs 0 to 3)
        String[] stations = {"Bengaluru", "Tumakuru", "Davangere", "Hubballi", "Belagavi"};
        int numSegments = stations.length - 1;
        int numSeats = 6; // Seats 1 to 6 in Coach C1

        // 2D Array: rows = seats (0 to 5), columns = route segments (0 to 3)
        // true = booked for that leg, false = available for that leg
        boolean[][] booked = new boolean[numSeats][numSegments];
        String[][] passengerManifest = new String[numSeats][numSegments];

        // Pre-populate sample segment bookings (note how Seat 1 is shared by two passengers on non-overlapping legs!)
        bookRange(booked, passengerManifest, 0, 0, 2, "R. Kulkarni"); // Bengaluru -> Davangere (Legs 0, 1)
        bookRange(booked, passengerManifest, 0, 2, 4, "N. Deshmukh"); // Davangere -> Belagavi  (Legs 2, 3)
        bookRange(booked, passengerManifest, 2, 1, 3, "P. Joshi");    // Tumakuru -> Hubballi   (Legs 1, 2)

        boolean running = true;
        System.out.println("=== MULTI-STOP TRAIN COACH RESERVATION SYSTEM ===");
        System.out.println("Route: Bengaluru (1) -> Tumakuru (2) -> Davangere (3) -> Hubballi (4) -> Belagavi (5)");

        while (running) {
            printSegmentGrid(stations, booked);

            System.out.println("\n1. Book a Seat Between Two Stations");
            System.out.println("2. Search Available Seats for a Specific Journey");
            System.out.println("3. Cancel Booking by Passenger Name");
            System.out.println("4. View Route Leg Load & Passenger Manifest");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            if (choice == 1) {
                printStations(stations);
                System.out.print("Enter Boarding Station (1-4): ");
                int startIdx = scanner.nextInt() - 1;
                System.out.print("Enter Destination Station (2-5): ");
                int endIdx = scanner.nextInt() - 1;

                if (startIdx < 0 || endIdx >= stations.length || startIdx >= endIdx) {
                    System.out.println(" Invalid station pair! Destination must come after boarding station.");
                    continue;
                }

                System.out.print("Choose Seat Number (1-" + numSeats + "): ");
                int seatIdx = scanner.nextInt() - 1;
                scanner.nextLine();

                if (seatIdx < 0 || seatIdx >= numSeats) {
                    System.out.println("Invalid seat number.");
                    continue;
                }

                // Check if all contiguous legs between startIdx and endIdx are free
                if (isSeatAvailable(booked[seatIdx], startIdx, endIdx)) {
                    System.out.print("Enter Passenger Name: ");
                    String name = scanner.nextLine().trim();
                    bookRange(booked, passengerManifest, seatIdx, startIdx, endIdx, name);
                    System.out.printf("Confirmed Seat %d for %s (%s -> %s).\n",
                            (seatIdx + 1), name, stations[startIdx], stations[endIdx]);
                } else {
                    System.out.printf("Seat %d is already occupied for part or all of %s -> %s!\n",
                            (seatIdx + 1), stations[startIdx], stations[endIdx]);
                }

            } else if (choice == 2) {
                printStations(stations);
                System.out.print("Enter Boarding Station (1-4): ");
                int startIdx = scanner.nextInt() - 1;
                System.out.print("Enter Destination Station (2-5): ");
                int endIdx = scanner.nextInt() - 1;

                if (startIdx < 0 || endIdx >= stations.length || startIdx >= endIdx) {
                    System.out.println("Invalid station pair.");
                    continue;
                }

                System.out.print("\n1Seats open for entire stretch (" + stations[startIdx] + " -> " + stations[endIdx] + "): ");
                boolean anyFound = false;
                for (int s = 0; s < numSeats; s++) {
                    if (isSeatAvailable(booked[s], startIdx, endIdx)) {
                        System.out.print("Seat " + (s + 1) + "  ");
                        anyFound = true;
                    }
                }
                if (!anyFound) {
                    System.out.print("None (coach full for this stretch)");
                }
                System.out.println();

            } else if (choice == 3) {
                System.out.print("Enter Passenger Name to cancel: ");
                String target = scanner.nextLine().trim();
                int clearedLegs = 0;

                for (int s = 0; s < numSeats; s++) {
                    for (int leg = 0; leg < numSegments; leg++) {
                        if (passengerManifest[s][leg] != null &&
                                passengerManifest[s][leg].equalsIgnoreCase(target)) {
                            booked[s][leg] = false;
                            passengerManifest[s][leg] = null;
                            clearedLegs++;
                        }
                    }
                }

                if (clearedLegs > 0) {
                    System.out.println(" Cancelled booking for " + target + " (" + clearedLegs + " segment(s) freed).");
                } else {
                    System.out.println("No reservation found under '" + target + "'.");
                }

            } else if (choice == 4) {
                printManifestReport(stations, booked, passengerManifest);

            } else if (choice == 5) {
                System.out.println("Closing Train Reservation System. Safe travels!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Checks whether a 1D row of segments is completely unbooked from startStation up to endStation
    public static boolean isSeatAvailable(boolean[] seatRow, int startStation, int endStation) {
        for (int leg = startStation; leg < endStation; leg++) {
            if (seatRow[leg]) {
                return false;
            }
        }
        return true;
    }

    // Marks contiguous route segments as booked across both parallel 2D arrays
    public static void bookRange(boolean[][] booked, String[][] manifest, int seat, int start, int end, String name) {
        for (int leg = start; leg < end; leg++) {
            booked[seat][leg] = true;
            manifest[seat][leg] = name;
        }
    }

    public static void printStations(String[] stations) {
        for (int i = 0; i < stations.length; i++) {
            System.out.print((i + 1) + "=" + stations[i] + (i < stations.length - 1 ? " | " : "\n"));
        }
    }

    // Renders the 2D seat-by-segment availability matrix
    public static void printSegmentGrid(String[] stations, boolean[][] booked) {
        System.out.println("\n-----------------------------------------------------------------------------");
        System.out.printf("%-8s | %-14s | %-14s | %-14s | %-14s\n",
                "Seat", "BLR -> TMK", "TMK -> DVG", "DVG -> UBL", "UBL -> BGM");
        System.out.println("-----------------------------------------------------------------------------");

        for (int s = 0; s < booked.length; s++) {
            System.out.printf("Seat %-3d | ", (s + 1));
            for (int leg = 0; leg < booked[s].length; leg++) {
                System.out.printf("%-14s | ", booked[s][leg] ? "  [BOOKED]" : "   Open");
            }
            System.out.println();
        }
        System.out.println("-----------------------------------------------------------------------------");
    }

    // Prints passenger details and occupancy percentage per route leg
    public static void printManifestReport(String[] stations, boolean[][] booked, String[][] manifest) {
        System.out.println("\n=== ROUTE LEG OCCUPANCY & PASSENGER MANIFEST ===");
        for (int leg = 0; leg < stations.length - 1; leg++) {
            int count = 0;
            System.out.printf("\nLeg %d (%s -> %s):\n", (leg + 1), stations[leg], stations[leg + 1]);
            for (int s = 0; s < booked.length; s++) {
                if (booked[s][leg]) {
                    count++;
                    System.out.printf("  • Seat %d: %s\n", (s + 1), manifest[s][leg]);
                }
            }
            if (count == 0) {
                System.out.println("  • No passengers booked on this leg.");
            }
            double loadPct = (count * 100.0) / booked.length;
            System.out.printf("  Load Factor: %d/%d seats (%.0f%%)\n", count, booked.length, loadPct);
        }
    }
}