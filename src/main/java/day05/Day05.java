package day05;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Set;
import java.util.HashSet;

/**
 * To solve https://adventofcode.com/2026/day/5
 * Solutions:
 * 
 * 
 * 
 * 
 * @author mat
 * 
 *         Part 1: 27045
 *         Part 2: 40365486
 * 
 * 
 */
public class Day05 {
    // Variables to run harness
    private static final boolean DEBUG = false;
    private static final boolean DEBUG2 = false;
    private static final boolean PART1 = true;
    private static final boolean PART2 = true;
    private static final String FILENAME = "Input.txt";
    // private static final String FILENAME = "Test1.txt";
    private static final String DISPLAY_TEXT = "The solution to part %d is %s and took %d milliseconds%n";

    // Variables for this problem
    List<String> keysAvailable = new ArrayList<>();

    /**
     * *****************************************************************************
     * Constructor. Read the input file and parse it into useful data
     * 
     * @param inputLines
     */
    public Day05(List<String> inputLines) {
        // Parse input here
        inputLines.forEach(line -> keysAvailable.addAll(List.of(line.split(" "))));
    }

    /**
     * *****************************************************************************
     * Solve part 1 of the puzzle
     * 
     * @return solution to part 1
     */
    public String solve1() {

        // Initialse the microwave
        Microwave microwave = new Microwave();

        Set<Integer> possibleDisplays = new HashSet<>();

        // We are looking for all sequences of 3 buttons which is 6^3 = 216 possible
        // combinations, so ok to brute force all of them
        for (String key1 : keysAvailable) {
            for (String key2 : keysAvailable) {
                for (String key3 : keysAvailable) {
                    // Process the sequence of 3 keys
                    microwave.reset();
                    microwave.pressKey(key1);
                    microwave.pressKey(key2);
                    microwave.pressKey(key3);

                    if (DEBUG) {
                        System.out.printf("Pressed keys: %s %s %s, Display: %d%n", key1, key2, key3,
                                microwave.getDisplayValue());
                    }

                    // We have a new possible display value
                    possibleDisplays.add(microwave.getDisplayValue());
                }
            }
        }

        if (DEBUG2) {
            System.out.println("Possible displays: " + possibleDisplays);
        }

        int returnValue = 0;
        for (int display : possibleDisplays) {
            returnValue += display;
        }

        return String.valueOf(returnValue);
    }

    /**
     * *****************************************************************************
     * Solve part 2 of the puzzle
     * 
     * Have two lists (actually one Set and one List), one which keeps all the
     * values we have seen and one which takes
     * values to try next. For each of the try next values, we attempt all possible
     * key
     * presses and add any new display values to the list of values to try.
     * 
     */
    public String solve2() {

        // Initialise the microwave
        Microwave microwave = new Microwave();

        Set<Integer> possibleDisplays = new HashSet<>();

        // Use this as a queue of values to try next
        List<Integer> valuesToTry = new ArrayList<>();
        valuesToTry.add(0);

        while (valuesToTry.size() > 0) {
            // Get the value at the front of the list to try next
            int value = valuesToTry.remove(0);

            // Try all keys with the current value
            for (String key : keysAvailable) {
                microwave.setDisplayValue(value);
                microwave.pressKey(key);
                int newValue = microwave.getDisplayValue();

                // If we have not seen this display value before, add it to the Set and List
                if (!possibleDisplays.contains(newValue)) {
                    possibleDisplays.add(newValue);
                    valuesToTry.add(newValue);
                }
            }

        }

        if (DEBUG2) {
            System.out.println("Possible displays: " + possibleDisplays);
        }

        long returnValue = 0;
        for (int display : possibleDisplays) {
            returnValue += display;
        }

        return String.valueOf(returnValue);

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
                .readAllLines(Paths.get(Objects.requireNonNull(Day05.class.getResource(FILENAME)).toURI()));

        Day05 dayObject = new Day05(lines);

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

    private class Microwave {

        private int displayValue = 0;

        /** The different kinds of key that can be pressed. */
        private enum KeyType {
            DIGIT, // [9]
            MULTIPLY, // [*9]
            DIVIDE, // [/2]
            REPLACE, // [1->9]
            OCT, // [oct]
            BACKSPACE // [bksp]
        }

        /** Pre-compiled pattern for each key type. Insertion order = match order. */
        private final Map<KeyType, Pattern> keyPatterns = new EnumMap<>(KeyType.class);

        public Microwave() {
            keyPatterns.put(KeyType.DIGIT, Pattern.compile("\\[(\\d+)\\]"));
            keyPatterns.put(KeyType.MULTIPLY, Pattern.compile("\\[\\*(\\d+)\\]"));
            keyPatterns.put(KeyType.DIVIDE, Pattern.compile("\\[/(\\d+)\\]"));
            keyPatterns.put(KeyType.REPLACE, Pattern.compile("\\[(\\d+)->(\\d+)\\]"));
            keyPatterns.put(KeyType.OCT, Pattern.compile("\\[oct\\]"));
            keyPatterns.put(KeyType.BACKSPACE, Pattern.compile("\\[bksp\\]"));
        }

        public void pressKey(String key) {

            // Find which pattern this key matches
            Matcher matcher = null;
            KeyType keyType = null;
            for (Map.Entry<KeyType, Pattern> entry : keyPatterns.entrySet()) {
                Matcher m = entry.getValue().matcher(key);
                if (m.matches()) {
                    keyType = entry.getKey();
                    matcher = m;
                    break;
                }
            }
            if (keyType == null) {
                throw new IllegalArgumentException("Unrecognised key: " + key);
            }

            int pastDisplay = displayValue;

            // Process the key. Numbers are available via matcher.group(n)
            switch (keyType) {
                case DIGIT -> {
                    int digit = Integer.parseInt(matcher.group(1));
                    if (displayValue == 0) {
                        displayValue = digit;
                    } else {
                        displayValue = displayValue * 10 + digit;
                    }
                }
                case MULTIPLY -> {
                    int multiplier = Integer.parseInt(matcher.group(1));
                    displayValue *= multiplier;
                }
                case DIVIDE -> {
                    int divisor = Integer.parseInt(matcher.group(1));
                    displayValue /= divisor;
                }
                case REPLACE -> {
                    int from = Integer.parseInt(matcher.group(1));
                    int to = Integer.parseInt(matcher.group(2));
                    displayValue = Integer
                            .parseInt(String.valueOf(displayValue).replace(String.valueOf(from), String.valueOf(to)));
                }
                case OCT -> {
                    displayValue = Integer.parseInt(Integer.toOctalString(displayValue));
                }
                case BACKSPACE -> {
                    displayValue /= 10;
                }
            }

            // Deal with numbers that exceed the display limit (9999)
            if (displayValue > 9999) {
                // Reset the value to what it was before we processed this key
                displayValue = pastDisplay;
            }

        }

        public int getDisplayValue() {
            return displayValue;
        }

        public void reset() {
            displayValue = 0;
        }

        public void setDisplayValue(int value) {
            displayValue = value;
        }
    }
}
