package day04;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;

/**
 * To solve https://adventofcode.com/2026/day/4
 * Solutions:
 * 
 * 
 * 
 * 
 * @author mat
 * 
 *         Part 1: 8041
 *         Part 2: 1601
 * 
 * 
 */
public class Day04 {
    // Variables to run harness
    private static final boolean DEBUG = false;
    private static final boolean PART1 = true;
    private static final boolean PART2 = true;
    private static final String FILENAME = "Input.txt";
    // private static final String FILENAME = "Test1.txt";
    // private static final String FILENAME = "Test2.txt";
    private static final String DISPLAY_TEXT = "The solution to part %d is %s and took %d milliseconds%n";

    // Variables for this problem
    List<String> barCodeList;
    String bigBarcode = null;

    /**
     * *****************************************************************************
     * Constructor. Read the input file and parse it into useful data
     * 
     * @param inputLines
     */
    public Day04(List<String> inputLines) {
        // Parse input here
        barCodeList = inputLines;

        // Concatenate all strings together into bigBarcode
        StringBuilder sb = new StringBuilder();
        for (String line : barCodeList) {
            sb.append(line);
        }
        bigBarcode = sb.toString();
    }

    /**
     * *****************************************************************************
     * Solve part 1 of the puzzle
     * 
     * @return solution to part 1
     */
    public String solve1() {

        int barCodeTotals = 0;

        for (String barCode : barCodeList) {

            int barCodeLenth = 0;
            for (barCodeLenth = 1; barCodeLenth <= barCode.length(); barCodeLenth++) {
                if (canSolveBarcodeAtLength(barCode, barCodeLenth)) {
                    if (DEBUG) {
                        System.out.printf("Can solve barcode at index %d%n", barCodeLenth);
                    }
                    break;
                }
            }
            barCodeTotals += barCodeLenth;
        }

        return String.valueOf(barCodeTotals);
    }

    /**
     * *****************************************************************************
     * Solve part 2 of the puzzle
     * 
     * @return
     */
    public String solve2() {

        int barCodeLenth = 0;
        for (barCodeLenth = 1; barCodeLenth <= bigBarcode.length(); barCodeLenth++) {
            if (canSolveBarcodeAtLength(bigBarcode, barCodeLenth)) {
                if (DEBUG) {
                    System.out.printf("Can solve barcode at row length %d%n", barCodeLenth);
                }
                break;
            }
        }

        return String.valueOf(barCodeLenth);
    }

    /*
     * *****************************************************************************
     * Other methods
     */

    
    /**
     * Check if the barcode can be solved with a sequence of the given length.  Break the barcode into rows of the given length 
     * and verify each column is all the same character or all the same and some '?' characters.
     * 
     * If a column contains all letter 'r' characters, then that column can be solved.
     * 
     * If the column contains some 'r' and some '?' characters then it can still be solved, as the '?' can match the 'r'.
     * 
     * If the column contains some 'r' and some 'o' characters, then that column cannot be solved as the 'r' and 'o' conflict.
     * 
     * 
     * @param barCode
     * @param rowLength
     * @return true or false depending on if this barcode can be solved at with a given row length.
     */
    private boolean canSolveBarcodeAtLength(String barCode, int rowLength) {
        int numRows = barCode.length() / rowLength +1;


        for (int col = 0; col < rowLength; col++) {
            char columnChar = '?';
            for (int row = 0; row < numRows; row++) {
                int index = row * rowLength + col;

                // If we have reached beyond the length, we are on the last line and have run out of characters
                if (index >= barCode.length()) {
                    break;
                }

                char currentChar = barCode.charAt(index);
                if (currentChar == '?') {
                    continue;
                }
                if (columnChar == '?') {
                    columnChar = currentChar;
                } else if (columnChar != currentChar) {
                    return false;
                }
            }
        }
        return true;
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
                .readAllLines(Paths.get(Objects.requireNonNull(Day04.class.getResource(FILENAME)).toURI()));

        Day04 dayObject = new Day04(lines);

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
