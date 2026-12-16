package Days;

import java.util.Scanner;

public class Day58 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for crew members, roles, and rolling 7-day max flight-duty limits (hrs)
        String[] crewNames = {"Capt. R. Rao", "FO A. Menon", "Purser S. Iyer", "FA K. Nair"};
        String[] roles = {"Captain", "First Officer", "Cabin Purser", "Flight Attendant"};
        double[] maxWeeklyDutyHrs = {45.0, 45.0, 50.0, 50.0};

        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        double maxDailyDutyHrs = 12.0;    // Max duty hours allowed in a single 24-hour day
        double minRestWindowHrs = 10.0;   // Minimum rest required between consecutive duty days (24 - dutyHrs >= 10)

        // 2D Array: rows = crew members (4), columns = days of the week (7)
        double[][] dutyHours = new double[crewNames.length][days.length];

        // Pre-populate realistic weekly flight-duty rosters
        dutyHours[0] = new double[]{8.5, 9.0, 0.0, 10.5, 14.5, 0.0, 6.0}; // 14.5h Fri (>12h daily & <10h rest!), 38.5h total
        dutyHours[1] = new double[]{8.0, 8.5, 9.0, 9.5, 10.5, 0.0, 0.0};  // 45.5h total (>45.0h weekly cap!)
        dutyHours[2] = new double[]{7.5, 8.0, 8.0, 0.0, 9.0, 8.5, 7.0};   // 48.0h total (Compliant)
        dutyHours[3] = new double[]{6.5, 7.0, 15.0, 0.0, 8.0, 7.5, 0.0};  // 15.0h Wed (>12h daily & <10h rest!)

        boolean running = true;
        System.out.println("=== AIRLINE CREW DUTY HOURS & REST-WINDOW COMPLIANCE TRACKER ===");
        System.out.printf("Rules: Max %.1f hrs/day | Min %.1f hrs rest between active days (Implied max active day = %.1f hrs)\n\n",
                maxDailyDutyHrs, minRestWindowHrs, (24.0 - minRestWindowHrs));

        while (running) {
            printRosterMatrix(crewNames, roles, maxWeeklyDutyHrs, days, dutyHours);

            System.out.println("\n1. Assign / Update Daily Flight-Duty Hours");
            System.out.println("2. Swap Duty Assignment Between Two Crew Members");
            System.out.println("3. Run Weekly Duty Limit & Rest-Window Compliance Audit");
            System.out.println("4. View Daily Crew Availability & Peak Workload Day");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Crew Member (1-" + crewNames.length + "): ");
                int crewIdx = scanner.nextInt() - 1;
                System.out.print("Select Day (1=Mon ... 7=Sun): ");
                int dayIdx = scanner.nextInt() - 1;

                if (!isValidCell(crewIdx, dayIdx, crewNames.length, days.length)) {
                    System.out.println("Invalid crew member or day selection.");
                    continue;
                }

                System.out.print("Enter flight-duty hours (0.0 - 24.0; enter 0 for off-duty): ");
                double hrs = scanner.nextDouble();

                if (hrs < 0.0 || hrs > 24.0) {
                    System.out.println("Duty hours must be between 0.0 and 24.0.");
                } else {
                    dutyHours[crewIdx][dayIdx] = hrs;
                    double impliedRest = (hrs > 0) ? (24.0 - hrs) : 24.0;
                    System.out.printf("Set %s on %s to %.1f duty hrs (Implied rest buffer: %.1f hrs).\n",
                            crewNames[crewIdx], days[dayIdx], hrs, impliedRest);
                }

            } else if (choice == 2) {
                System.out.print("Select Day for duty swap (1=Mon ... 7=Sun): ");
                int dayIdx = scanner.nextInt() - 1;
                System.out.print("First Crew ID (1-" + crewNames.length + "): ");
                int c1 = scanner.nextInt() - 1;
                System.out.print("Second Crew ID (1-" + crewNames.length + "): ");
                int c2 = scanner.nextInt() - 1;

                if (!isValidCell(c1, dayIdx, crewNames.length, days.length) ||
                        !isValidCell(c2, dayIdx, crewNames.length, days.length) || c1 == c2) {
                    System.out.println("Invalid day or crew IDs.");
                } else {
                    double temp = dutyHours[c1][dayIdx];
                    dutyHours[c1][dayIdx] = dutyHours[c2][dayIdx];
                    dutyHours[c2][dayIdx] = temp;
                    System.out.printf("Swapped %s duty hours: %s now %.1f hrs | %s now %.1f hrs.\n",
                            days[dayIdx], crewNames[c1], dutyHours[c1][dayIdx],
                            crewNames[c2], dutyHours[c2][dayIdx]);
                }

            } else if (choice == 3) {
                runComplianceAudit(crewNames, roles, maxWeeklyDutyHrs, days, dutyHours,
                        maxDailyDutyHrs, minRestWindowHrs);

            } else if (choice == 4) {
                printDailyWorkloadReport(crewNames, days, dutyHours);

            } else if (choice == 5) {
                System.out.println("Closing Crew Compliance Tracker. Flight ops roster saved!");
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

    // Displays the 2D crew-by-day duty grid alongside weekly totals and individual caps
    public static void printRosterMatrix(String[] names, String[] roles, double[] weeklyCaps,
                                         String[] days, double[][] hours) {
        System.out.println("\n------------------------------------------------------------------------------------------------------------");
        System.out.printf("ID | %-14s | %-16s | %-5s | %-5s | %-5s | %-5s | %-5s | %-5s | %-5s | %-12s\n",
                "Crew Member", "Role", days[0], days[1], days[2], days[3], days[4], days[5], days[6], "Weekly/Cap");
        System.out.println("------------------------------------------------------------------------------------------------------------");

        for (int r = 0; r < names.length; r++) {
            double weekSum = 0;
            System.out.printf("%-2d | %-14s | %-16s | ", (r + 1), names[r], roles[r]);
            for (int c = 0; c < days.length; c++) {
                System.out.printf("%4.1f  | ", hours[r][c]);
                weekSum += hours[r][c];
            }
            String flag = (weekSum > weeklyCaps[r]) ? "!" : " ";
            System.out.printf("%4.1f/%-4.0f%s\n", weekSum, weeklyCaps[r], flag);
        }
        System.out.println("------------------------------------------------------------------------------------------------------------");
        System.out.println("! = Weekly duty exceeds crew member's maximum permitted hours");
    }

    // Checks weekly caps, single-day duty limits, and back-to-back rest windows across each row
    public static void runComplianceAudit(String[] names, String[] roles, double[] weeklyCaps,
                                          String[] days, double[][] hours,
                                          double maxDaily, double minRest) {
        System.out.println("\n=== FLIGHT-DUTY & REST-WINDOW COMPLIANCE AUDIT ===");
        int violationCount = 0;

        for (int r = 0; r < names.length; r++) {
            double weekTotal = 0;
            boolean crewFlagged = false;

            for (int c = 0; c < hours[r].length; c++) {
                double dHrs = hours[r][c];
                weekTotal += dHrs;

                // 1. Check single-day maximum duty ceiling
                if (dHrs > maxDaily) {
                    System.out.printf("DAILY CAP BREACH : %-14s on %-3s worked %.1f hrs (Max: %.1f hrs)\n",
                            names[r], days[c], dHrs, maxDaily);
                    violationCount++;
                    crewFlagged = true;
                }

                // 2. Check rest window when two consecutive days both have active duty
                if (c < hours[r].length - 1 && dHrs > 0 && hours[r][c + 1] > 0) {
                    double restGap = 24.0 - dHrs;
                    if (restGap < minRest) {
                        System.out.printf("REST WINDOW BREACH: %-14s between %-3s and %-3s has %.1f hrs rest (Min: %.1f hrs)\n",
                                names[r], days[c], days[c + 1], restGap, minRest);
                        violationCount++;
                        crewFlagged = true;
                    }
                }
            }

            // 3. Check rolling 7-day weekly duty ceiling
            if (weekTotal > weeklyCaps[r]) {
                System.out.printf(" WEEKLY CAP BREACH: %-14s (%-16s) logged %.1f / %.1f hrs (+%.1f hrs over limit)\n",
                        names[r], roles[r], weekTotal, weeklyCaps[r], (weekTotal - weeklyCaps[r]));
                violationCount++;
                crewFlagged = true;
            }

            if (!crewFlagged) {
                System.out.printf("COMPLIANT         : %-14s (%-16s) — %.1f / %.1f hrs, all rest windows valid\n",
                        names[r], roles[r], weekTotal, weeklyCaps[r]);
            }
        }

        System.out.println("-------------------------------------------------------------------------------------------");
        System.out.println("Total Compliance Violations Found: " + violationCount);
    }

    // Scans each day column to count active crew and locate the highest total duty day
    public static void printDailyWorkloadReport(String[] names, String[] days, double[][] hours) {
        System.out.println("\n=== DAILY CREW COVERAGE & WORKLOAD REPORT ===");
        int peakDayIdx = 0;
        double maxDayHrs = -1;

        for (int c = 0; c < days.length; c++) {
            int activeCrew = 0;
            double dayHrs = 0;

            for (int r = 0; r < names.length; r++) {
                if (hours[r][c] > 0) {
                    activeCrew++;
                    dayHrs += hours[r][c];
                }
            }

            if (dayHrs > maxDayHrs) {
                maxDayHrs = dayHrs;
                peakDayIdx = c;
            }

            System.out.printf("• %-4s: %d/%d crew on duty | %5.1f total duty hrs\n",
                    days[c], activeCrew, names.length, dayHrs);
        }

        System.out.printf("\nPeak Duty Day: %s (%.1f combined crew duty hours)\n",
                days[peakDayIdx], maxDayHrs);
    }
}