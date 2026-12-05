package day01;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.util.HashMap;

/**
 * To solve https://adventofcode.com/2026/day/1
 * Solutions:
 * 
 * 
 * 
 * 
 * @author mat
 * 
 *         Part 1: 208811148
 *         Part 2: 36672000
 * 
 * 
 */
public class Day01 {
    // Variables to run harness
    private static final boolean DEBUG = false;
    private static final boolean PART1 = true;
    private static final boolean PART2 = true;
    private static final String FILENAME = "Input.txt";
    // private static final String FILENAME = "Test1.txt";
    private static final String DISPLAY_TEXT = "The solution to part %d is %s and took %d milliseconds%n";

    // Variables for this problem
    HashMap<Integer, Integer> idMap = new HashMap<>();
    List<Integer> idList = new ArrayList<>();
    List<Integer> sortedIds = null;

    /**
     * *****************************************************************************
     * Constructor. Read the input file and parse it into useful data
     * 
     * @param inputLines
     */
    public Day01(List<String> inputLines) {
        // Parse input here
        inputLines.forEach(line -> idList.add(Integer.parseInt(line)));
    }

    /**
     * *****************************************************************************
     * Solve part 1 of the puzzle
     * 
     * @return solution to part 1
     */
    public String solve1() {
        // Loop through the idList adding items to the idMap
        for (Integer id : idList) {
            idMap.put(id, idMap.getOrDefault(id, 0) + 1);
        }

        // Now get a list of ids sorted by their frequency
        sortedIds = new ArrayList<>(idMap.keySet());
        sortedIds.sort((a, b) -> idMap.get(b) - idMap.get(a));

        if (DEBUG) {
            // Print the sorted ids and their frequencies
            for (Integer id : sortedIds) {
                System.out.println("ID: " + id + ", Frequency: " + idMap.get(id));
            }
        }

        int result = sortedIds.get(0) * sortedIds.get(1) * sortedIds.get(2);

        return String.valueOf(result);
    }

    /**
     * *****************************************************************************
     * Solve part 2 of the puzzle
     * 
     * @return
     */
    public String solve2() {

        // Return the 3 least frequent items.
        int numberOfIds = sortedIds.size();
        int result = sortedIds.get(numberOfIds - 1) * sortedIds.get(numberOfIds - 2) * sortedIds.get(numberOfIds - 3);

        return String.valueOf(result);

    }

    /*
     * *****************************************************************************
     * Other methods
     */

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
                .readAllLines(Paths.get(Objects.requireNonNull(Day01.class.getResource(FILENAME)).toURI()));

        Day01 dayObject = new Day01(lines);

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
