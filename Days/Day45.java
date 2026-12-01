package Days;

import java.util.Scanner;

public class Day45 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int rows = 4;
        int cols = 5;

        // 2D Arrays tracking student names and assigned exam versions ('A', 'B', or '-')
        String[][] seats = new String[rows][cols];
        char[][] examForms = new char[rows][cols];

        // Initialize empty classroom
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                seats[r][c] = "EMPTY";
                examForms[r][c] = '-';
            }
        }

        // Pre-populate sample students
        seats[0][0] = "Aarav";   examForms[0][0] = 'A';
        seats[0][1] = "Priya";   examForms[0][1] = 'A'; // Intentional conflict with Aarav!
        seats[0][3] = "Rohan";   examForms[0][3] = 'B';
        seats[1][1] = "Meera";   examForms[1][1] = 'B';
        seats[2][2] = "Vikram";  examForms[2][2] = 'A';
        seats[2][3] = "Ananya";  examForms[2][3] = 'B';

        boolean running = true;
        System.out.println("=== CLASSROOM EXAM SEATING & PROCTOR VALIDATOR ===");

        while (running) {
            printClassroom(seats, examForms);

            System.out.println("\n1. Assign Student to a Desk");
            System.out.println("2. Swap Two Desks");
            System.out.println("3. Scan for Adjacent Same-Form Cheating Risks");
            System.out.println("4. Auto-Assign Alternating Exam Forms (A / B)");
            System.out.println("5. Clear a Desk");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            if (choice == 1) {
                System.out.print("Enter Row (1-" + rows + ") and Desk (1-" + cols + "): ");
                int r = scanner.nextInt() - 1;
                int c = scanner.nextInt() - 1;
                scanner.nextLine();

                if (!isValidSeat(r, c, rows, cols)) {
                    System.out.println(" Invalid row or desk number.");
                    continue;
                }

                System.out.print("Enter Student First Name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Enter Exam Form (A or B): ");
                char form = scanner.nextLine().toUpperCase().charAt(0);

                if (form != 'A' && form != 'B') {
                    System.out.println(" Exam form must be A or B.");
                    continue;
                }

                seats[r][c] = name;
                examForms[r][c] = form;
                System.out.println(" Seated " + name + " (Form " + form + ") at Row " + (r + 1) + ", Desk " + (c + 1) + ".");

            } else if (choice == 2) {
                System.out.print("Enter Seat 1 Row and Desk: ");
                int r1 = scanner.nextInt() - 1;
                int c1 = scanner.nextInt() - 1;
                System.out.print("Enter Seat 2 Row and Desk: ");
                int r2 = scanner.nextInt() - 1;
                int c2 = scanner.nextInt() - 1;

                if (isValidSeat(r1, c1, rows, cols) && isValidSeat(r2, c2, rows, cols)) {
                    String tempName = seats[r1][c1];
                    seats[r1][c1] = seats[r2][c2];
                    seats[r2][c2] = tempName;

                    char tempForm = examForms[r1][c1];
                    examForms[r1][c1] = examForms[r2][c2];
                    examForms[r2][c2] = tempForm;

                    System.out.println(" Swapped seats (" + (r1 + 1) + "," + (c1 + 1) + ") and (" + (r2 + 1) + "," + (c2 + 1) + ").");
                } else {
                    System.out.println(" One or both seat coordinates are out of bounds.");
                }

            } else if (choice == 3) {
                auditSeatingConflicts(seats, examForms);

            } else if (choice == 4) {
                // Assign alternating A/B forms based on (row + col) parity for seated students
                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        if (!seats[r][c].equals("EMPTY")) {
                            examForms[r][c] = ((r + c) % 2 == 0) ? 'A' : 'B';
                        }
                    }
                }
                System.out.println("🛡 Auto-assigned checkerboard Forms A & B to all occupied desks!");

            } else if (choice == 5) {
                System.out.print("Enter Row (1-" + rows + ") and Desk (1-" + cols + ") to clear: ");
                int r = scanner.nextInt() - 1;
                int c = scanner.nextInt() - 1;

                if (isValidSeat(r, c, rows, cols)) {
                    seats[r][c] = "EMPTY";
                    examForms[r][c] = '-';
                    System.out.println(" Desk (" + (r + 1) + ", " + (c + 1) + ") is now empty.");
                } else {
                    System.out.println(" Invalid coordinates.");
                }

            } else if (choice == 6) {
                System.out.println("Closing Exam Proctor Tool. Good luck with the exam!");
                running = false;
            } else {
                System.out.println(" Invalid option. Choose between 1 and 6.");
            }
        }

        scanner.close();
    }

    public static boolean isValidSeat(int r, int c, int rows, int cols) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    // Checks right and down neighbors for every occupied seat to avoid duplicate conflict reports
    public static void auditSeatingConflicts(String[][] seats, char[][] forms) {
        System.out.println("\n PROCTORING AUDIT REPORT:");
        int conflicts = 0;

        for (int r = 0; r < seats.length; r++) {
            for (int c = 0; c < seats[r].length; c++) {
                if (seats[r][c].equals("EMPTY")) continue;

                // Check neighbor directly to the right
                if (c + 1 < seats[r].length && !seats[r][c + 1].equals("EMPTY")) {
                    if (forms[r][c] == forms[r][c + 1]) {
                        System.out.printf(" Side-by-side Form %c conflict: %s (%d,%d) & %s (%d,%d)\n",
                                forms[r][c], seats[r][c], r + 1, c + 1, seats[r][c + 1], r + 1, c + 2);
                        conflicts++;
                    }
                }

                // Check neighbor directly behind
                if (r + 1 < seats.length && !seats[r + 1][c].equals("EMPTY")) {
                    if (forms[r][c] == forms[r + 1][c]) {
                        System.out.printf(" Front-to-back Form %c conflict: %s (%d,%d) & %s (%d,%d)\n",
                                forms[r][c], seats[r][c], r + 1, c + 1, seats[r + 1][c], r + 2, c + 1);
                        conflicts++;
                    }
                }
            }
        }

        if (conflicts == 0) {
            System.out.println(" Zero conflicts found! No adjacent students share the same exam form.");
        } else {
            System.out.println("Total conflicts detected: " + conflicts);
        }
    }

    // Renders the 2D classroom layout
    public static void printClassroom(String[][] seats, char[][] forms) {
        System.out.println("\n                        [ WHITEBOARD / FRONT ]");
        System.out.println("-------------------------------------------------------------------------");
        for (int r = 0; r < seats.length; r++) {
            System.out.print("Row " + (r + 1) + " | ");
            for (int c = 0; c < seats[r].length; c++) {
                if (seats[r][c].equals("EMPTY")) {
                    System.out.print("  [Empty]   | ");
                } else {
                    System.out.printf("%-7s(%c) | ", seats[r][c], forms[r][c]);
                }
            }
            System.out.println();
        }
        System.out.println("-------------------------------------------------------------------------");
    }
}
