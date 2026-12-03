package day03;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import common.CharMatrix;

/**
 * To solve https://adventofcode.com/2026/day/3
 * Solutions:
 * 
 * 
 * 
 * 
 * @author mat
 * 
 *         Part 1: 392
 *         Part 2: 1976
 * 
 * 
 */
public class Day03 {
    // Variables to run harness
    private static final boolean DEBUG1 = false; // Shows each square check
    private static final boolean DEBUG2 = false; // Shows found squares
    private static final boolean PART1 = true;
    private static final boolean PART2 = true;
    private static final String FILENAME = "Input.txt";
    // private static final String FILENAME = "Test18.txt";
    private static final String DISPLAY_TEXT = "The solution to part %d is %s and took %d miliseconds%n";

    // Variables for this problem
    private CharMatrix charMatrix = null;

    /**
     * *****************************************************************************
     * Constructor. Read the input file and parse it into useful data
     * 
     * @param inputLines
     */
    public Day03(List<String> inputLines) {
        // Parse input here
        charMatrix = new CharMatrix(inputLines);

    }

    /**
     * *****************************************************************************
     * Solve part 1 of the puzzle
     * 
     * @return solution to part 1
     */
    public String solve1() {

        int foundSquare = 0;

        // Loop thought every possible top-left-corner, stop just before the end
        // because we cannot have a square starting on the last row or column
        for (int row = 0; row < charMatrix.getRows() - 1; row++) {
            for (int col = 0; col < charMatrix.getCols() - 1; col++) {
                if (charMatrix.get(col, row) == '#') {
                    // Process each top-left-corner at (col, row)
                    foundSquare += countSquares(col, row);
                }
            }
        }

        return String.valueOf(foundSquare);
    }

    /**
     * *****************************************************************************
     * Solve part 2 of the puzzle
     * 
     * @return
     */
    public String solve2() {

        int foundSquare = 0;

        // Loop thought every possible top-left-corner, stop just before the end
        // because we cannot have a square starting on the last row or column
        for (int row = 0; row < charMatrix.getRows() - 1; row++) {
            for (int col = 0; col < charMatrix.getCols() - 1; col++) {
                if (charMatrix.get(col, row) == '#') {
                    // Process each top-left-corner at (col, row)
                    foundSquare += countRotatedSquares(col, row);
                }
            }
        }

        return String.valueOf(foundSquare);

    }

    /*
     * *****************************************************************************
     * Other methods
     */

    /**
     * Given a starting position, the fact that we can only go up and the
     * constrinats
     * of the mitrix, look for squares of increasing size starting from that
     * position.
     * 
     * @param col
     * @param row
     * @return
     */
    private int countSquares(int col, int row) {
        int foundSquares = 0;

        // Calculate the maximum side length of the square
        int maxDimension = Math.min(charMatrix.getCols() - col, charMatrix.getRows() - row);

        // Iterate from square size of 1 (0 is not valid) to maximum dimension
        for (int squareSideSize = 1; squareSideSize < maxDimension; squareSideSize++) {
            if (isSquare(col, row, squareSideSize)) {
                foundSquares++;
            }
        }
        return foundSquares;
    }

    /**
     * Given the start point and size, do we have a square at that location?
     */
    private boolean isSquare(int col, int row, int size) {
        if (charMatrix.get(col + size, row + size) == '#' &&
                charMatrix.get(col + size, row) == '#' &&
                charMatrix.get(col, row + size) == '#') {
            return true;
        }
        return false;
    }

    /**
     * Given a starting position, the fact that we can only go up through the matrix
     * and the constraints of the matrix, look for squares of increasing size
     * starting from that position.
     * 
     * To that we then have to add an offset to check for rotated squares.
     * 
     * @param col
     * @param row
     * @return
     */
    private int countRotatedSquares(int col, int row) {
        int foundSquares = 0;

        // The maximum dimension for a rotated square is determined by the larger of the
        // remaining columns and rows.
        int maxDimension = Math.max(charMatrix.getCols() - col, charMatrix.getRows() - row);

        // Iterate from suare size of 1 (0 is not valid) to maximum dimension
        for (int squareSideSize = 1; squareSideSize < maxDimension; squareSideSize++) {

            // Max rotation is actually the size of teh square.
            int maxRotation = squareSideSize;

            // Iterate through the rotations
            for (int offset = maxRotation * -1 + 1; offset <= maxRotation; offset++) {
                if (isRotatedSquare(col, row, squareSideSize, offset)) {
                    foundSquares++;
                }
            }
        }
        return foundSquares;
    }

    /**
     * Given the start point, size and offset, do we have a square at that location?
     * 
     * @param col    The starting column of the square.
     * @param row    The starting row of the square.
     * @param size   The size of the square.
     * @param offset The rotation offset of the square. Could be negative.
     * @return True if a rotated square exists at the specified location, false
     *         otherwise.
     * 
     */
    private boolean isRotatedSquare(int col, int row, int size, int offset) {
        if (DEBUG1) {
            System.out.printf("Checking rotated square at col=%d, row=%d, size=%d, offset=%d.  Square=", col, row, size,
                    offset);
        }

        // Is the point in the matrix?
        if (!isValidPosition(col, row, size, offset)) {
            if (DEBUG1) {
                System.out.println("false on bounds check");
            }
            return false;
        }

        // Check if the other 3 corners of the rotated square are '#'.
        if (charMatrix.get(col + size - offset, row + size + offset) == '#' &&
                charMatrix.get(col + size, row + offset) == '#' &&
                charMatrix.get(col - offset, row + size) == '#') {

            if (DEBUG2) {
                // Show what we have found in the temporary matrix.
                showRotatedSquare(col, row, size, offset);
            }

            if (DEBUG1) {
                System.out.println("true");
            }
            return true;
        }

        if (DEBUG1) {
            System.out.println("false");
        }
        return false;
    }

    
    /**
     * Checks if the specified position and the corners of a rotated square of the given size and offset are within the bounds of the matrix.
     * 
     * @param col The column index of the top-left corner of the square.
     * @param row The row index of the top-left corner of the square.
     * @param size The size of the square.
     * @param offset The offset used for rotation.
     * @return Returns true if all the corners of the rotated square are within the matrix bounds, false otherwise.
     */
    private boolean isValidPosition(int col, int row, int size, int offset) {
        return col >= 0 && col < charMatrix.getCols() && row >= 0 && row < charMatrix.getRows() &&
               col + size - offset >= 0 && col + size - offset < charMatrix.getCols() &&
               row + size + offset >= 0 && row + size + offset < charMatrix.getRows() &&
               col + size >= 0 && col + size < charMatrix.getCols() &&
               row + offset >= 0 && row + offset < charMatrix.getRows() &&
               col - offset >= 0 && col - offset < charMatrix.getCols() &&
               row + size >= 0 && row + size < charMatrix.getRows();
    }

    /**
     * Displays a temporary matrix showing the rotated square at the specified position with the given size and offset.
     * 
     * @param col The column index of the top-left corner of the square.
     * @param row The row index of the top-left corner of the square.
     * @param size The size of the square.
     * @param offset The offset used for rotation.
     */
    private void showRotatedSquare(int col, int row, int size, int offset) {
        CharMatrix tempCm = new CharMatrix(charMatrix.getCols(), charMatrix.getRows());
        tempCm.fill('.');
        tempCm.set(col + size - offset, row + size + offset, '#');
        tempCm.set(col + size, row + offset, '#');
        tempCm.set(col - offset, row + size, '#');
        tempCm.set(col, row, '#');
        System.out.println(tempCm);
    }

    /**
     * *****************************************************************************
     * Main method with test harness
     * 
     * @param args
     * @throws IOException
     * @throws URISyntaxException
     */
    public static void main(String[] args) throws IOException, URISyntaxException {
        String solve1 = null;
        String solve2 = null;

        // Open and read the input file
        final List<String> lines = Files
                .readAllLines(Paths.get(Objects.requireNonNull(Day03.class.getResource(FILENAME)).toURI()));

        Day03 dayObject = new Day03(lines);

        // Time how long the tests take
        long startTime = System.currentTimeMillis();
        long endTimeSolve1 = startTime;
        long endTimeSolve2 = 0;
        if (PART1) {
            solve1 = dayObject.solve1();
            endTimeSolve1 = System.currentTimeMillis();
            System.out.printf(DISPLAY_TEXT, 1, solve1, endTimeSolve1 - startTime);
        }

        if (PART2) {
            solve2 = dayObject.solve2();
            endTimeSolve2 = System.currentTimeMillis();
            System.out.printf(DISPLAY_TEXT, 2, solve2, endTimeSolve2 - endTimeSolve1);
        }
    }

    /*
     * *****************************************************************************
     * Extra classes and records
     */
}
