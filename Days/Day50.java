package Days;

import java.util.Scanner;

public class Day50 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Parallel 1D arrays for candidates and their party labels
        String[] candidates = {"A. Deshpande", "K. Menon", "R. Gowda", "S. Fernandes"};
        String[] parties = {"Progressive Front", "United Civic", "People's Alliance", "Independent"};

        // Parallel 1D arrays for polling booths and maximum registered voters per booth
        String[] booths = {"Booth 1 (North)", "Booth 2 (Central)", "Booth 3 (South)", "Booth 4 (East)"};
        int[] registeredVoters = {500, 650, 480, 520};

        // 2D Array: rows = candidates (4), columns = polling booths (4)
        int[][] votes = new int[candidates.length][booths.length];

        // Pre-populate sample ballot counts from incoming booths
        votes[0][0] = 145; votes[0][1] = 210; votes[0][2] = 110;
        votes[1][0] = 160; votes[1][1] = 185; votes[1][2] = 140;
        votes[2][0] = 85;  votes[2][1] = 120; votes[2][2] = 95;
        votes[3][0] = 30;  votes[3][1] = 45;  votes[3][2] = 25;

        boolean running = true;
        System.out.println("=== CONSTITUENCY ELECTION VOTE TALLYING SYSTEM ===");

        while (running) {
            printTallyMatrix(candidates, parties, booths, votes, registeredVoters);

            System.out.println("\n1. Record / Add Ballot Batch for a Candidate at a Booth");
            System.out.println("2. Correct / Overwrite Vote Count at a Specific Cell");
            System.out.println("3. Declare Constituency Winner, Vote Share & Victory Margin");
            System.out.println("4. View Booth-by-Booth Leader & Turnout Audit");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            if (choice == 1 || choice == 2) {
                System.out.print("Select Candidate (1-" + candidates.length + "): ");
                int candIdx = scanner.nextInt() - 1;
                System.out.print("Select Polling Booth (1-" + booths.length + "): ");
                int boothIdx = scanner.nextInt() - 1;

                if (candIdx < 0 || candIdx >= candidates.length || boothIdx < 0 || boothIdx >= booths.length) {
                    System.out.println("Invalid candidate or booth number.");
                    continue;
                }

                System.out.print(choice == 1 ? "Enter votes to add: " : "Enter corrected vote total: ");
                int count = scanner.nextInt();

                if (count < 0) {
                    System.out.println("Vote count cannot be negative.");
                    continue;
                }

                // Calculate projected total votes at this booth to prevent exceeding registered voters
                int currentBoothTotal = getBoothTotal(votes, boothIdx);
                int projectedTotal = (choice == 1)
                        ? (currentBoothTotal + count)
                        : (currentBoothTotal - votes[candIdx][boothIdx] + count);

                if (projectedTotal > registeredVoters[boothIdx]) {
                    System.out.printf("AUDIT BLOCKED: Total votes (%d) would exceed registered voters (%d) at %s!\n",
                            projectedTotal, registeredVoters[boothIdx], booths[boothIdx]);
                } else {
                    votes[candIdx][boothIdx] = (choice == 1) ? (votes[candIdx][boothIdx] + count) : count;
                    System.out.printf(" Updated %s at %s -> %d votes.\n",
                            candidates[candIdx], booths[boothIdx], votes[candIdx][boothIdx]);
                }

            } else if (choice == 3) {
                declareConstituencyResults(candidates, parties, votes);

            } else if (choice == 4) {
                printBoothAudit(candidates, booths, votes, registeredVoters);

            } else if (choice == 5) {
                System.out.println("Closing Election Tally System. Results certified!");
                running = false;
            } else {
                System.out.println("Invalid option. Choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Sums all candidate votes down a single polling booth column
    public static int getBoothTotal(int[][] votes, int boothCol) {
        int sum = 0;
        for (int r = 0; r < votes.length; r++) {
            sum += votes[r][boothCol];
        }
        return sum;
    }

    // Renders the 2D candidate-by-booth tally matrix with row and column totals
    public static void printTallyMatrix(String[] candidates, String[] parties, String[] booths,
                                        int[][] votes, int[] registered) {
        System.out.println("\n------------------------------------------------------------------------------------------");
        System.out.printf("ID | %-15s | %-9s | %-9s | %-9s | %-9s | %-10s\n",
                "Candidate", "Booth 1", "Booth 2", "Booth 3", "Booth 4", "Total Votes");
        System.out.println("------------------------------------------------------------------------------------------");

        int[] boothSums = new int[booths.length];
        int grandTotal = 0;

        for (int r = 0; r < candidates.length; r++) {
            int candSum = 0;
            System.out.printf("%-2d | %-15s | ", (r + 1), candidates[r]);
            for (int c = 0; c < booths.length; c++) {
                System.out.printf("%-9d | ", votes[r][c]);
                candSum += votes[r][c];
                boothSums[c] += votes[r][c];
            }
            grandTotal += candSum;
            System.out.printf("%-10d\n", candSum);
        }

        System.out.println("------------------------------------------------------------------------------------------");
        System.out.printf("   | %-15s | ", "Votes Polled");
        for (int c = 0; c < booths.length; c++) {
            System.out.printf("%d/%-5d | ", boothSums[c], registered[c]);
        }
        System.out.printf("%-10d\n", grandTotal);
        System.out.println("------------------------------------------------------------------------------------------");
    }

    // Aggregates row totals to rank top two candidates and calculate victory margin
    public static void declareConstituencyResults(String[] candidates, String[] parties, int[][] votes) {
        int[] candidateTotals = new int[candidates.length];
        int totalValidVotes = 0;

        for (int r = 0; r < candidates.length; r++) {
            for (int c = 0; c < votes[r].length; c++) {
                candidateTotals[r] += votes[r][c];
            }
            totalValidVotes += candidateTotals[r];
        }

        if (totalValidVotes == 0) {
            System.out.println("No votes recorded yet.");
            return;
        }

        // Find first-place and runner-up indices
        int firstIdx = 0;
        int secondIdx = -1;

        for (int i = 1; i < candidateTotals.length; i++) {
            if (candidateTotals[i] > candidateTotals[firstIdx]) {
                secondIdx = firstIdx;
                firstIdx = i;
            } else if (secondIdx == -1 || candidateTotals[i] > candidateTotals[secondIdx]) {
                secondIdx = i;
            }
        }

        System.out.println("\n=== OFFICIAL CONSTITUENCY RESULTS ===");
        for (int i = 0; i < candidates.length; i++) {
            double share = (candidateTotals[i] * 100.0) / totalValidVotes;
            System.out.printf("• %-15s (%-17s): %4d votes (%.2f%%)\n",
                    candidates[i], parties[i], candidateTotals[i], share);
        }

        int margin = candidateTotals[firstIdx] - candidateTotals[secondIdx];
        System.out.println("--------------------------------------------------");
        if (margin == 0) {
            System.out.println("TIE DETECTED between " + candidates[firstIdx] + " and " + candidates[secondIdx] + "!");
        } else {
            System.out.printf("PROJECTED WINNER: %s (%s) by a margin of %d vote(s)!\n",
                    candidates[firstIdx], parties[firstIdx], margin);
        }
    }

    // Analyzes each booth column independently to report turnout % and booth-level leader
    public static void printBoothAudit(String[] candidates, String[] booths, int[][] votes, int[] registered) {
        System.out.println("\n=== POLLING BOOTH TURNOUT & LEADER AUDIT ===");
        for (int c = 0; c < booths.length; c++) {
            int boothVotes = 0;
            int leaderRow = 0;

            for (int r = 0; r < candidates.length; r++) {
                boothVotes += votes[r][c];
                if (votes[r][c] > votes[leaderRow][c]) {
                    leaderRow = r;
                }
            }

            double turnoutPct = (boothVotes * 100.0) / registered[c];
            String leaderText = (boothVotes == 0) ? "No votes yet"
                    : candidates[leaderRow] + " (" + votes[leaderRow][c] + " votes)";
            System.out.printf("%-18s | Turnout: %3d/%3d (%.1f%%) | Leading: %s\n",
                    booths[c], boothVotes, registered[c], turnoutPct, leaderText);
        }
    }
}
