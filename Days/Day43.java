package Days;

import java.util.Scanner;

public class Day43 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 9x9 Sudoku board (0 represents an empty cell)
        int[][] board = {
                {5, 3, 0, 0, 7, 0, 0, 0, 0},
                {6, 0, 0, 1, 9, 5, 0, 0, 0},
                {0, 9, 8, 0, 0, 0, 0, 6, 0},
                {8, 0, 0, 0, 6, 0, 0, 0, 3},
                {4, 0, 0, 8, 0, 3, 0, 0, 1},
                {7, 0, 0, 0, 2, 0, 0, 0, 6},
                {0, 6, 0, 0, 0, 0, 2, 8, 0},
                {0, 0, 0, 4, 1, 9, 0, 0, 5},
                {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };

        // Track which cells are locked starting clues so the player cannot overwrite them
        boolean[][] isLocked = new boolean[9][9];
        int emptyCells = 0;

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] != 0) {
                    isLocked[r][c] = true;
                } else {
                    emptyCells++;
                }
            }
        }

        System.out.println("=== 2D SUDOKU INTERACTIVE VALIDATOR ===");
        System.out.println("Fill all empty cells (.) with numbers 1-9 without repeating in any row, column, or 3x3 box.");

        while (emptyCells > 0) {
            printBoard(board);
            System.out.println("Empty cells remaining: " + emptyCells);

            System.out.print("\nEnter Row (1-9), Column (1-9), and Number (1-9, or 0 to clear) separated by spaces: ");
            int r = scanner.nextInt() - 1;
            int c = scanner.nextInt() - 1;
            int num = scanner.nextInt();

            // Validate coordinates and number range
            if (r < 0 || r >= 9 || c < 0 || c >= 9 || num < 0 || num > 9) {
                System.out.println(" Invalid input! Row and column must be 1-9, and number must be 0-9.");
                continue;
            }

            // Prevent editing original puzzle clues
            if (isLocked[r][c]) {
                System.out.println(" Cell (" + (r + 1) + ", " + (c + 1) + ") is a starting clue and cannot be changed!");
                continue;
            }

            // Handle clearing a cell
            if (num == 0) {
                if (board[r][c] != 0) {
                    board[r][c] = 0;
                    emptyCells++;
                    System.out.println(" Cleared cell (" + (r + 1) + ", " + (c + 1) + ").");
                }
                continue;
            }

            // Temporarily clear current value before checking rules so replacing a number works cleanly
            int previousVal = board[r][c];
            board[r][c] = 0;

            if (isValidMove(board, r, c, num)) {
                board[r][c] = num;
                if (previousVal == 0) {
                    emptyCells--;
                }
                System.out.println(" Placed " + num + " at (" + (r + 1) + ", " + (c + 1) + ").");
            } else {
                board[r][c] = previousVal; // Restore previous value on invalid move
                System.out.println(" Rule violation! " + num + " already exists in that row, column, or 3x3 box.");
            }
        }

        printBoard(board);
        System.out.println("\n CONGRATULATIONS! You completed the Sudoku puzzle!");
        scanner.close();
    }

    // Validates Sudoku constraints across row, column, and 3x3 subgrid
    public static boolean isValidMove(int[][] board, int row, int col, int num) {
        // 1. Check row and column simultaneously
        for (int i = 0; i < 9; i++) {
            if (board[row][i] == num || board[i][col] == num) {
                return false;
            }
        }

        // 2. Check the 3x3 subgrid containing (row, col)
        int boxStartRow = (row / 3) * 3;
        int boxStartCol = (col / 3) * 3;

        for (int r = boxStartRow; r < boxStartRow + 3; r++) {
            for (int c = boxStartCol; c < boxStartCol + 3; c++) {
                if (board[r][c] == num) {
                    return false;
                }
            }
        }

        return true;
    }

    // Renders the 9x9 grid with 3x3 box dividers
    public static void printBoard(int[][] board) {
        System.out.println("\n    1 2 3   4 5 6   7 8 9");
        System.out.println("  +-------+-------+-------+");
        for (int r = 0; r < 9; r++) {
            System.out.print((r + 1) + " | ");
            for (int c = 0; c < 9; c++) {
                System.out.print((board[r][c] == 0 ? "." : board[r][c]) + " ");
                if ((c + 1) % 3 == 0) {
                    System.out.print("| ");
                }
            }
            System.out.println();
            if ((r + 1) % 3 == 0) {
                System.out.println("  +-------+-------+-------+");
            }
        }
    }
}