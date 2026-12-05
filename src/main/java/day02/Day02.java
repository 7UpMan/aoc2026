package day02;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.ArrayList;

/**
 * To solve https://adventofcode.com/2026/day/2
 * Solutions:
 * 
 * 
 * 
 * 
 * @author mat
 * 
 *         Part 1: 3368
 *         Part 2: 5629
 * 
 * 
 */
public class Day02 {
    // Variables to run harness
    private static final boolean DEBUG = false;
    private static final boolean PART1 = true;
    private static final boolean PART2 = true;
    private static final String FILENAME = "Input.txt";
    // private static final String FILENAME = "Test1.txt";
    // private static final String FILENAME = "Test2.txt";
    private static final String DISPLAY_TEXT = "The solution to part %d is %s and took %d milliseconds%n";

    // Variables for this problem
    private List<String> stringSteps = new ArrayList<>();
    private List<List<Integer>> intSteps = new ArrayList<>();
    private List<List<Integer>> arraySteps = new ArrayList<>();

    /**
     * *****************************************************************************
     * Constructor. Read the input file and parse it into useful data
     * 
     * @param inputLines
     */
    public Day02(List<String> inputLines) {
        // Parse input here
        inputLines.forEach(line -> stringSteps.add(line));

        // Convert stringSteps to intSteps
        for (String step : stringSteps) {
            List<Integer> intStep = new ArrayList<>();
            for (char c : step.toCharArray()) {
                intStep.add(mapColor(c));
            }
            intSteps.add(intStep);

            // See how many of each step there are
            List<Integer> stepCounts = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                stepCounts.add(0);
            }
            for (int i : intStep) {
                stepCounts.set(i, stepCounts.get(i) + 1);
            }
            arraySteps.add(stepCounts);
        }
    }


    /**
     * *****************************************************************************
     * Solve part 1 of the puzzle
     * 
     * @return solution to part 1
     */
    public String solve1() {

        // Result
        long returnValue = 0;

        // Loop though each intStep in intSteps
        for (List<Integer> promlem : intSteps) {
            
            returnValue = 0;
            int currentPosition = 0;

            // Process each intStep here
            for (Integer nextWaypoint : promlem) {
                // If nextWaypoing is the same as currentPosition, stepSize will be 6

                if (nextWaypoint == currentPosition) {
                    returnValue += 6;
                } else {
                    // Process each waypoint here
                    int stepSize = (nextWaypoint - currentPosition + 6) % 6;
                    currentPosition = nextWaypoint;
                    returnValue += stepSize;
                }
            }

            if (DEBUG) {
                System.out.printf("Problem: %s, Return Value: %d%n", promlem, returnValue);
            }
            
        }

        return String.valueOf(returnValue);
    }

    /**
     * *****************************************************************************
     * Solve part 2 of the puzzle
     * 
     * @return
     */
    public String solve2() {

        // Result
        int returnValue = 0;

        // Loop though each arrayStep in arraySteps
        for (List<Integer> stepCounts : arraySteps) {
            
            // calculate the total number of steps for this arrayStep
            int stepsRemaining = 0;
            for (int i = 0; i < 6; i++) {
                stepsRemaining += stepCounts.get(i);
            }

            if (DEBUG) {
                System.out.printf("Step Counts: %s, totalSteps: %d%n", stepCounts, stepsRemaining);
            }
            
            int currentPosition = 0;
            int stepsTaken = 0;

            while (stepsRemaining > 0) {
                // Use the current position if available
                if (stepCounts.get(currentPosition) > 0) {
                    stepCounts.set(currentPosition, stepCounts.get(currentPosition) - 1);
                    stepsTaken += 6;
                    stepsRemaining--;
                } else {
                    // Find the next available position by stepping back until a non-zero count is found
                    int nextPosition = currentPosition;
                    while (stepCounts.get(nextPosition) == 0) {
                        nextPosition = (nextPosition + 5) % 6; // step back to find the next available position
                    }
                    stepsTaken += ((nextPosition - currentPosition + 6) % 6);
                    currentPosition = nextPosition;
                    stepCounts.set(currentPosition, stepCounts.get(currentPosition) - 1);
                    stepsRemaining--;
                }
            }

            if (DEBUG) {
                System.out.printf("Steps Taken: %d%n", stepsTaken);
            }

            returnValue = stepsTaken;
        }

        return String.valueOf(returnValue);

    }

    /*
     * *****************************************************************************
     * Other methods
     */

    
    // Map, r=0, o=1, y=2, g=3, b=4, v=5
    private int mapColor(char c) {
        switch (c) {
            case 'r': return 0;
            case 'o': return 1;
            case 'y': return 2;
            case 'g': return 3;
            case 'b': return 4;
            case 'v': return 5;
            default: throw new IllegalArgumentException("Unknown color: " + c);
        }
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
                .readAllLines(Paths.get(Objects.requireNonNull(Day02.class.getResource(FILENAME)).toURI()));

        Day02 dayObject = new Day02(lines);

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
