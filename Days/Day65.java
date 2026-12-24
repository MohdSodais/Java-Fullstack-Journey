package Days;

import java.util.Scanner;

public class Day65 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for library zones and active outlet-load budget (amps) per zone
        String[] zones = {"Quiet Floor", "Group Pods", "Media Loft"};
        int[] zoneAmpsLimit = {60, 45, 75};
        int[] zoneAmpsUsed = {30, 15, 45};

        // 2D Array: 0 = Free, 1 = Booked, 2 = Plugged In (Booked + Power)
        int[][] carrels = {
                {2, 0, 1, 0},
                {1, 0, 0, 2},
                {2, 2, 0, 1}
        };

        boolean running = true;
        System.out.println("=== STUDY ROOM BOOKING & POWER MATRIX ===");

        while (running) {
            printGrid(zones, zoneAmpsUsed, zoneAmpsLimit, carrels);

            System.out.println("\n1. Book Room  \n2. Toggle Power Plug  \n3. Release Room4  \n4. Exit");
            System.out.print("Choice: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Zone (1-3) and Room (1-4): ");
                int z = scanner.nextInt() - 1;
                int c = scanner.nextInt() - 1;

                if (!inBounds(z, c, carrels)) {
                    System.out.println("Out of range.");
                } else if (carrels[z][c] != 0) {
                    System.out.println("Room is already booked.");
                } else {
                    carrels[z][c] = 1;
                    System.out.printf("Booked %s Room %d.\n", zones[z], (c + 1));
                }

            } else if (choice == 2) {
                System.out.print("Zone (1-3) and Room (1-4): ");
                int z = scanner.nextInt() - 1;
                int c = scanner.nextInt() - 1;

                if (!inBounds(z, c, carrels) || carrels[z][c] == 0) {
                    System.out.println("Book the room first.");
                } else if (carrels[z][c] == 1) {
                    if (zoneAmpsUsed[z] + 15 > zoneAmpsLimit[z]) {
                        System.out.println("Zone power limit reached.");
                    } else {
                        carrels[z][c] = 2;
                        zoneAmpsUsed[z] += 15;
                        System.out.println("Plugged in (+15A).");
                    }
                } else {
                    carrels[z][c] = 1;
                    zoneAmpsUsed[z] = Math.max(0, zoneAmpsUsed[z] - 15);
                    System.out.println("Unplugged (-15A).");
                }

            } else if (choice == 3) {
                System.out.print("Zone (1-3) and Room (1-4): ");
                int z = scanner.nextInt() - 1;
                int c = scanner.nextInt() - 1;

                if (!inBounds(z, c, carrels) || carrels[z][c] == 0) {
                    System.out.println("Room is already free.");
                } else {
                    if (carrels[z][c] == 2) {
                        zoneAmpsUsed[z] = Math.max(0, zoneAmpsUsed[z] - 15);
                    }
                    carrels[z][c] = 0;
                    System.out.printf("Released %s Room %d.\n", zones[z], (c + 1));
                }

            } else if (choice == 4) {
                running = false;
            } else {
                System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }

    static boolean inBounds(int z, int c, int[][] grid) {
        return z >= 0 && z < grid.length && c >= 0 && c < grid[z].length;
    }

    static void printGrid(String[] zones, int[] used, int[] limit, int[][] carrels) {
        System.out.println("\nZone          | C1   | C2   | C3   | C4   | Power (A)");
        System.out.println("--------------+------+------+------+------+-----------");
        int freeCount = 0;

        for (int z = 0; z < zones.length; z++) {
            System.out.printf("%-13s | ", zones[z]);
            for (int c = 0; c < carrels[z].length; c++) {
                String tag = switch (carrels[z][c]) {
                    case 0 -> { freeCount++; yield "FREE"; }
                    case 1 -> "BOOK";
                    default -> "PWR";
                };
                System.out.printf("%-4s | ", tag);
            }
            System.out.printf("%2d/%-2dA\n", used[z], limit[z]);
        }
        System.out.println("Free rooms: " + freeCount);
    }
}
