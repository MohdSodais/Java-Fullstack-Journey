package Days;

import java.util.Scanner;

public class Day46 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri"};
        String[] timeSlots = {
                "09:00 AM",
                "10:00 AM",
                "11:00 AM",
                "12:00 PM",
                "01:00 PM",
                "02:00 PM",
                "03:00 PM"
        };

        // 2D Array: rows = hourly time slots (7), columns = weekdays (5)
        String[][] timetable = new String[timeSlots.length][days.length];

        // Pre-populate sample university courses
        timetable[0][0] = "CS101 (Lecture)";
        timetable[1][0] = "CS101 (Lecture)";
        timetable[2][1] = "MATH204";
        timetable[0][2] = "CS101 (Lab)";
        timetable[1][2] = "CS101 (Lab)";
        timetable[4][3] = "PHYS110";
        timetable[3][4] = "ENG102";

        boolean running = true;
        System.out.println("=== UNIVERSITY COURSE TIMETABLE & CLASH DETECTOR ===");

        while (running) {
            printTimetable(timetable, days, timeSlots);

            System.out.println("\n1. Schedule a Course (Single or Multi-Hour Block)");
            System.out.println("2. Drop / Remove a Course by Code");
            System.out.println("3. Find All Free Time Slots on a Specific Day");
            System.out.println("4. Weekly Workload Summary");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            if (choice == 1) {
                System.out.print("Enter Course Code (e.g., BIO105): ");
                String courseCode = scanner.nextLine().trim().toUpperCase();

                System.out.print("Enter Day (1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri): ");
                int dayIdx = scanner.nextInt() - 1;

                System.out.print("Enter Start Hour Slot (1=09:00 AM ... " + timeSlots.length + "=03:00 PM): ");
                int startSlot = scanner.nextInt() - 1;

                System.out.print("Enter Duration in hours (1-3): ");
                int duration = scanner.nextInt();

                // Validate indices and duration bounds
                if (dayIdx < 0 || dayIdx >= days.length || startSlot < 0 ||
                        duration < 1 || startSlot + duration > timeSlots.length) {
                    System.out.println(" Invalid day, start time, or duration exceeds 03:00 PM.");
                    continue;
                }

                // Clash Detection: check every slot in the requested range BEFORE writing
                boolean hasClash = false;
                for (int s = startSlot; s < startSlot + duration; s++) {
                    if (timetable[s][dayIdx] != null) {
                        System.out.printf(" CLASH DETECTED on %s at %s — already booked by [%s]!\n",
                                days[dayIdx], timeSlots[s], timetable[s][dayIdx]);
                        hasClash = true;
                    }
                }

                // Commit course to timetable only if all contiguous slots are free
                if (!hasClash) {
                    for (int s = startSlot; s < startSlot + duration; s++) {
                        timetable[s][dayIdx] = courseCode;
                    }
                    System.out.printf(" Scheduled [%s] on %s starting at %s (%d hr).\n",
                            courseCode, days[dayIdx], timeSlots[startSlot], duration);
                }

            } else if (choice == 2) {
                System.out.print("Enter Course Code to drop (exact or partial match): ");
                String target = scanner.nextLine().trim().toUpperCase();
                int removedSlots = 0;

                for (int r = 0; r < timeSlots.length; r++) {
                    for (int c = 0; c < days.length; c++) {
                        if (timetable[r][c] != null && timetable[r][c].toUpperCase().contains(target)) {
                            timetable[r][c] = null;
                            removedSlots++;
                        }
                    }
                }

                if (removedSlots > 0) {
                    System.out.println(" Removed " + removedSlots + " scheduled hour(s) matching '" + target + "'.");
                } else {
                    System.out.println(" No scheduled classes found matching '" + target + "'.");
                }

            } else if (choice == 3) {
                System.out.print("Enter Day to inspect (1=Mon ... 5=Fri): ");
                int dayIdx = scanner.nextInt() - 1;

                if (dayIdx >= 0 && dayIdx < days.length) {
                    System.out.println("\n Open Slots on " + days[dayIdx] + ":");
                    boolean anyFree = false;
                    for (int r = 0; r < timeSlots.length; r++) {
                        if (timetable[r][dayIdx] == null) {
                            System.out.println("• " + timeSlots[r]);
                            anyFree = true;
                        }
                    }
                    if (!anyFree) {
                        System.out.println("No free slots — fully booked!");
                    }
                } else {
                    System.out.println(" Invalid day number.");
                }

            } else if (choice == 4) {
                printWorkloadSummary(timetable, days, timeSlots);

            } else if (choice == 5) {
                System.out.println("Closing Timetable Manager. Have a great semester!");
                running = false;
            } else {
                System.out.println(" Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Prints the 2D weekly timetable grid
    public static void printTimetable(String[][] grid, String[] days, String[] slots) {
        System.out.println("\n------------------------------------------------------------------------------------------");
        System.out.printf("%-10s | ", "Time");
        for (String day : days) {
            System.out.printf("%-15s| ", day);
        }
        System.out.println("\n------------------------------------------------------------------------------------------");

        for (int r = 0; r < slots.length; r++) {
            System.out.printf("%-10s | ", slots[r]);
            for (int c = 0; c < days.length; c++) {
                String cell = (grid[r][c] == null) ? "---" : grid[r][c];
                System.out.printf("%-15s| ", cell);
            }
            System.out.println();
        }
        System.out.println("------------------------------------------------------------------------------------------");
    }

    // Calculates total class hours per weekday (column-wise count)
    public static void printWorkloadSummary(String[][] grid, String[] days, String[] slots) {
        System.out.println("\n=== WEEKLY CLASS HOURS SUMMARY ===");
        int totalHours = 0;

        for (int c = 0; c < days.length; c++) {
            int dayHours = 0;
            for (int r = 0; r < slots.length; r++) {
                if (grid[r][c] != null) {
                    dayHours++;
                }
            }
            totalHours += dayHours;
            System.out.printf("%-4s: %d hour(s) scheduled\n", days[c], dayHours);
        }
        System.out.println("----------------------------------");
        System.out.println("Total Weekly Class Load: " + totalHours + " / " + (slots.length * days.length) + " hours");
    }
}