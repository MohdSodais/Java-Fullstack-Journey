package Days;

import java.util.Scanner;

public class Day55 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for store employees, roles, and hourly base pay rates (₹/hr)
        String[] employees = {"R. Deshmukh", "S. Nair", "A. Kulkarni", "P. Gowda", "M. Fernandes"};
        String[] roles = {"Store Manager", "Shift Lead", "Cashier", "Floor Associate", "Stock Clerk"};
        double[] hourlyRates = {450.0, 320.0, 220.0, 210.0, 200.0};

        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        double regularHourCap = 40.0;     // Hours beyond 40/week earn 1.5x overtime pay
        double overtimeMultiplier = 1.5;

        // 2D Array: rows = employees (5), columns = days of the week (7)
        double[][] hoursWorked = new double[employees.length][days.length];

        // Pre-populate realistic weekly shift schedules
        hoursWorked[0] = new double[]{8.0, 8.5, 8.0, 9.0, 8.5, 4.0, 0.0}; // 46.0 hrs (6.0 hrs OT!)
        hoursWorked[1] = new double[]{8.0, 8.0, 8.0, 8.0, 8.0, 0.0, 0.0}; // 40.0 hrs (Exact regular cap)
        hoursWorked[2] = new double[]{6.0, 6.0, 0.0, 7.5, 8.0, 8.5, 6.0}; // 42.0 hrs (2.0 hrs OT!)
        hoursWorked[3] = new double[]{5.0, 5.0, 6.0, 0.0, 6.0, 8.0, 7.0}; // 37.0 hrs (Regular only)
        hoursWorked[4] = new double[]{7.0, 7.0, 7.0, 7.0, 7.0, 0.0, 0.0}; // 35.0 hrs (Regular only)

        boolean running = true;
        System.out.println("=== RETAIL STAFF SHIFT HOURS & OVERTIME PAYROLL MATRIX ===");
        System.out.printf("Standard Workweek: %.0f hrs | Overtime Multiplier: %.1fx base rate\n",
                regularHourCap, overtimeMultiplier);

        while (running) {
            printTimesheetMatrix(employees, roles, days, hoursWorked, regularHourCap);

            System.out.println("\n1. Log / Edit Employee Shift Hours for a Day");
            System.out.println("2. Swap Shifts Between Two Employees on the Same Day");
            System.out.println("3. Generate Itemized Weekly Payroll & Overtime Breakdown");
            System.out.println("4. View Daily Store Floor Coverage & Labor Cost Audit");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Select Employee (1-" + employees.length + "): ");
                int empIdx = scanner.nextInt() - 1;
                System.out.print("Select Day (1=Mon ... 7=Sun): ");
                int dayIdx = scanner.nextInt() - 1;

                if (empIdx < 0 || empIdx >= employees.length || dayIdx < 0 || dayIdx >= days.length) {
                    System.out.println("Invalid employee or day selection.");
                    continue;
                }

                System.out.print("Enter hours worked (0.0 - 16.0): ");
                double hrs = scanner.nextDouble();

                if (hrs < 0.0 || hrs > 16.0) {
                    System.out.println("Shift hours must be between 0.0 and 16.0.");
                } else {
                    hoursWorked[empIdx][dayIdx] = hrs;
                    System.out.printf("Updated %s (%s) on %s to %.1f hrs.\n",
                            employees[empIdx], roles[empIdx], days[dayIdx], hrs);
                }

            } else if (choice == 2) {
                System.out.print("Select Day for shift swap (1=Mon ... 7=Sun): ");
                int dayIdx = scanner.nextInt() - 1;
                System.out.print("Enter First Employee ID (1-" + employees.length + "): ");
                int emp1 = scanner.nextInt() - 1;
                System.out.print("Enter Second Employee ID (1-" + employees.length + "): ");
                int emp2 = scanner.nextInt() - 1;

                if (dayIdx < 0 || dayIdx >= days.length ||
                        emp1 < 0 || emp1 >= employees.length ||
                        emp2 < 0 || emp2 >= employees.length || emp1 == emp2) {
                    System.out.println("Invalid day or employee IDs.");
                } else {
                    double tempHrs = hoursWorked[emp1][dayIdx];
                    hoursWorked[emp1][dayIdx] = hoursWorked[emp2][dayIdx];
                    hoursWorked[emp2][dayIdx] = tempHrs;
                    System.out.printf("Swapped %s shift hours between %s (%.1f hrs) and %s (%.1f hrs).\n",
                            days[dayIdx], employees[emp1], hoursWorked[emp1][dayIdx],
                            employees[emp2], hoursWorked[emp2][dayIdx]);
                }

            } else if (choice == 3) {
                printPayrollReport(employees, roles, hourlyRates, hoursWorked, regularHourCap, overtimeMultiplier);

            } else if (choice == 4) {
                printDailyCoverageAudit(employees, hourlyRates, days, hoursWorked);

            } else if (choice == 5) {
                System.out.println("Closing Staff Payroll Matrix. Timesheets locked!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Displays the 2D employee-by-day timesheet grid with weekly totals and overtime indicators
    public static void printTimesheetMatrix(String[] emps, String[] roles, String[] days,
                                            double[][] hours, double regCap) {
        System.out.println("\n----------------------------------------------------------------------------------------------------");
        System.out.printf("ID | %-13s | %-15s | %-5s | %-5s | %-5s | %-5s | %-5s | %-5s | %-5s | %-8s\n",
                "Employee", "Role", days[0], days[1], days[2], days[3], days[4], days[5], days[6], "Total");
        System.out.println("----------------------------------------------------------------------------------------------------");

        for (int r = 0; r < emps.length; r++) {
            double rowHours = 0;
            System.out.printf("%-2d | %-13s | %-15s | ", (r + 1), emps[r], roles[r]);
            for (int c = 0; c < days.length; c++) {
                System.out.printf("%4.1f  | ", hours[r][c]);
                rowHours += hours[r][c];
            }
            String otTag = (rowHours > regCap) ? "OT" : "  ";
            System.out.printf("%5.1f %s\n", rowHours, otTag);
        }
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.println("OT = Exceeds " + (int) regCap + " regular hours (1.5x Overtime Pay Active)");
    }

    // Splits each employee's weekly hours into regular vs. overtime brackets to compute gross pay
    public static void printPayrollReport(String[] emps, String[] roles, double[] rates,
                                          double[][] hours, double regCap, double otMult) {
        System.out.println("\n=== WEEKLY ITEMIZED PAYROLL & OVERTIME REPORT ===");
        double totalGrossPayroll = 0;
        double totalOvertimeExpense = 0;

        for (int r = 0; r < emps.length; r++) {
            double totalHrs = 0;
            for (int c = 0; c < hours[r].length; c++) {
                totalHrs += hours[r][c];
            }

            double regularHrs = Math.min(totalHrs, regCap);
            double overtimeHrs = Math.max(0.0, totalHrs - regCap);

            double regularPay = regularHrs * rates[r];
            double overtimePay = overtimeHrs * rates[r] * otMult;
            double grossPay = regularPay + overtimePay;

            totalGrossPayroll += grossPay;
            totalOvertimeExpense += overtimePay;

            System.out.printf("• %-13s (₹%3.0f/hr): Reg %4.1fh (₹%,7.2f) + OT %4.1fh (₹%,6.2f) = ₹%,8.2f\n",
                    emps[r], rates[r], regularHrs, regularPay, overtimeHrs, overtimePay, grossPay);
        }

        System.out.println("----------------------------------------------------------------------------------------");
        System.out.printf("Total Weekly Gross Payroll: ₹%,.2f  (Includes ₹%,.2f in Overtime Premiums)\n",
                totalGrossPayroll, totalOvertimeExpense);
    }

    // Scans each day column to check floor staffing headcount and daily wage expenditure
    public static void printDailyCoverageAudit(String[] emps, double[] rates, String[] days, double[][] hours) {
        System.out.println("\n=== DAILY STORE COVERAGE & WAGE COST AUDIT ===");
        for (int c = 0; c < days.length; c++) {
            int staffOnDuty = 0;
            double dayTotalHours = 0;
            double dayBaseWageCost = 0;

            for (int r = 0; r < emps.length; r++) {
                if (hours[r][c] > 0) {
                    staffOnDuty++;
                    dayTotalHours += hours[r][c];
                    dayBaseWageCost += hours[r][c] * rates[r];
                }
            }

            String coverageWarning = (staffOnDuty < 3) ? " LOW STAFFING (<3)" : "";
            System.out.printf("%-4s: %d staff scheduled | %4.1f total floor hrs | Base Labor Cost: ₹%,7.2f%s\n",
                    days[c], staffOnDuty, dayTotalHours, dayBaseWageCost, coverageWarning);
        }
    }
}