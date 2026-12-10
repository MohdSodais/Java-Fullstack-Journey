package Days;

import java.util.Scanner;

public class Day52 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for fitness classes, instructors, and room capacity limits
        String[] classNames = {"Morning HIIT", "Power Yoga", "Spin Cycling", "Strength Lab", "Core Pilates"};
        String[] instructors = {"Coach Vikram", "Ananya R.", "Coach Arjun", "Meera K.", "Sneha D."};
        int[] roomCapacity = {15, 20, 12, 16, 18};

        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

        // 2D Array: rows = fitness classes (5), columns = operating days (6)
        // Stores current booked member count for each class/day slot
        int[][] bookings = new int[classNames.length][days.length];

        // Pre-populate realistic weekly studio sign-ups
        bookings[0][0] = 14; bookings[0][2] = 15; bookings[0][4] = 12; // Morning HIIT
        bookings[1][1] = 18; bookings[1][3] = 20; bookings[1][5] = 19; // Power Yoga
        bookings[2][0] = 12; bookings[2][2] = 11; bookings[2][5] = 12; // Spin Cycling
        bookings[3][1] = 10; bookings[3][3] = 14;                      // Strength Lab
        bookings[4][0] = 9;  bookings[4][4] = 15; bookings[4][5] = 17; // Core Pilates

        boolean running = true;
        System.out.println("=== FITNESS STUDIO WEEKLY CLASS & CAPACITY MATRIX ===");

        while (running) {
            printScheduleMatrix(classNames, instructors, roomCapacity, days, bookings);

            System.out.println("\n1. Check In / Book Member(s) into a Class");
            System.out.println("2. Cancel / Check Out Member(s) from a Class");
            System.out.println("3. Find All Available Spots on a Specific Day");
            System.out.println("4. View Class Popularity & Studio Utilization Report");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Class (1-" + classNames.length + "): ");
                int classIdx = scanner.nextInt() - 1;
                System.out.print("Select Day (1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri, 6=Sat): ");
                int dayIdx = scanner.nextInt() - 1;

                if (!isValidSlot(classIdx, dayIdx, classNames.length, days.length)) {
                    System.out.println("Invalid class or day selection.");
                    continue;
                }

                int spotsLeft = roomCapacity[classIdx] - bookings[classIdx][dayIdx];
                if (spotsLeft == 0) {
                    System.out.printf("FULL: %s on %s is at max capacity (%d/%d)!\n",
                            classNames[classIdx], days[dayIdx],
                            bookings[classIdx][dayIdx], roomCapacity[classIdx]);
                    continue;
                }

                System.out.printf("Spots open in %s (%s): %d. Enter number of members to check in: ",
                        classNames[classIdx], days[dayIdx], spotsLeft);
                int count = scanner.nextInt();

                if (count <= 0) {
                    System.out.println("Number of members must be at least 1.");
                } else if (count > spotsLeft) {
                    System.out.printf("Cannot book %d members — only %d spot(s) left in %s!\n",
                            count, spotsLeft, classNames[classIdx]);
                } else {
                    bookings[classIdx][dayIdx] += count;
                    System.out.printf("Checked in %d member(s) for %s on %s (%d/%d booked).\n",
                            count, classNames[classIdx], days[dayIdx],
                            bookings[classIdx][dayIdx], roomCapacity[classIdx]);
                }

            } else if (choice == 2) {
                System.out.print("Select Class (1-" + classNames.length + "): ");
                int classIdx = scanner.nextInt() - 1;
                System.out.print("Select Day (1=Mon ... 6=Sat): ");
                int dayIdx = scanner.nextInt() - 1;

                if (!isValidSlot(classIdx, dayIdx, classNames.length, days.length)) {
                    System.out.println("Invalid class or day selection.");
                    continue;
                }

                if (bookings[classIdx][dayIdx] == 0) {
                    System.out.println("No active bookings to cancel for that slot.");
                    continue;
                }

                System.out.printf("Currently booked: %d. Enter cancellations to process: ",
                        bookings[classIdx][dayIdx]);
                int cancelCount = scanner.nextInt();

                if (cancelCount <= 0 || cancelCount > bookings[classIdx][dayIdx]) {
                    System.out.println("Cancellation count must be between 1 and " + bookings[classIdx][dayIdx] + ".");
                } else {
                    bookings[classIdx][dayIdx] -= cancelCount;
                    System.out.printf("Cancelled %d spot(s) for %s on %s (%d/%d booked).\n",
                            cancelCount, classNames[classIdx], days[dayIdx],
                            bookings[classIdx][dayIdx], roomCapacity[classIdx]);
                }

            } else if (choice == 3) {
                System.out.print("Enter Day to inspect (1=Mon ... 6=Sat): ");
                int dayIdx = scanner.nextInt() - 1;

                if (dayIdx >= 0 && dayIdx < days.length) {
                    System.out.println("\nOPEN CLASS AVAILABILITY FOR " + days[dayIdx].toUpperCase() + ":");
                    for (int r = 0; r < classNames.length; r++) {
                        int open = roomCapacity[r] - bookings[r][dayIdx];
                        String tag = (open == 0) ? "[WAITLIST ONLY]" : (open + " spot(s) open");
                        System.out.printf("• %-14s (%-12s): %2d/%2d — %s\n",
                                classNames[r], instructors[r], bookings[r][dayIdx], roomCapacity[r], tag);
                    }
                } else {
                    System.out.println("Invalid day number.");
                }

            } else if (choice == 4) {
                printUtilizationReport(classNames, instructors, roomCapacity, days, bookings);

            } else if (choice == 5) {
                System.out.println("Closing Fitness Studio Scheduler. Great workout week!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    public static boolean isValidSlot(int r, int c, int numClasses, int numDays) {
        return r >= 0 && r < numClasses && c >= 0 && c < numDays;
    }

    // Displays the 2D class-by-day booking matrix against each class's parallel room capacity
    public static void printScheduleMatrix(String[] classes, String[] instructors, int[] cap,
                                           String[] days, int[][] bookings) {
        System.out.println("\n---------------------------------------------------------------------------------------------------");
        System.out.printf("ID | %-13s | %-12s | %-8s | %-8s | %-8s | %-8s | %-8s | %-8s\n",
                "Class", "Instructor", days[0], days[1], days[2], days[3], days[4], days[5]);
        System.out.println("---------------------------------------------------------------------------------------------------");

        for (int r = 0; r < classes.length; r++) {
            System.out.printf("%-2d | %-13s | %-12s | ", (r + 1), classes[r], instructors[r]);
            for (int c = 0; c < days.length; c++) {
                String cell = bookings[r][c] + "/" + cap[r];
                if (bookings[r][c] == cap[r]) {
                    cell += "*"; // Mark sold-out sessions
                }
                System.out.printf("%-8s | ", cell);
            }
            System.out.println();
        }
        System.out.println("---------------------------------------------------------------------------------------------------");
        System.out.println("* = Sold Out (At Max Room Capacity)");
    }

    // Computes weekly occupancy percentage per class and identifies the busiest day of the week
    public static void printUtilizationReport(String[] classes, String[] instructors, int[] cap,
                                              String[] days, int[][] bookings) {
        System.out.println("\n=== WEEKLY CLASS POPULARITY & UTILIZATION REPORT ===");
        int totalBookedAllWeek = 0;
        int totalCapacityAllWeek = 0;

        for (int r = 0; r < classes.length; r++) {
            int classBooked = 0;
            int soldOutSessions = 0;
            for (int c = 0; c < days.length; c++) {
                classBooked += bookings[r][c];
                if (bookings[r][c] == cap[r]) {
                    soldOutSessions++;
                }
            }
            int weeklyMax = cap[r] * days.length;
            totalBookedAllWeek += classBooked;
            totalCapacityAllWeek += weeklyMax;

            double utilPct = (classBooked * 100.0) / weeklyMax;
            System.out.printf("• %-13s (%-12s): %3d/%3d spots (%.1f%%) | Sold-out days: %d\n",
                    classes[r], instructors[r], classBooked, weeklyMax, utilPct, soldOutSessions);
        }

        // Column-wise scan to find the busiest studio day
        int busiestDayIdx = 0;
        int maxDayFootfall = -1;
        for (int c = 0; c < days.length; c++) {
            int daySum = 0;
            for (int r = 0; r < classes.length; r++) {
                daySum += bookings[r][c];
            }
            if (daySum > maxDayFootfall) {
                maxDayFootfall = daySum;
                busiestDayIdx = c;
            }
        }

        double overallPct = (totalBookedAllWeek * 100.0) / totalCapacityAllWeek;
        System.out.println("------------------------------------------------------------------------------");
        System.out.printf("Overall Weekly Studio Utilization: %d/%d spots (%.1f%%)\n",
                totalBookedAllWeek, totalCapacityAllWeek, overallPct);
        System.out.printf("Busiest Day of the Week: %s (%d total member check-ins)\n",
                days[busiestDayIdx], maxDayFootfall);
    }
}
