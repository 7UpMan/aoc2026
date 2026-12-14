package day07;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import day07.Day07.Coordinate;

/**
 * To solve https://adventofcode.com/2026/day/7
 * Solutions:
 * 
 * 
 * 
 * 
 * @author mat
 * 
 *         Part 1: 17147,16737
 *         Part 2: 17124,14708
 * 
 * 
 */
public class Day07 {
    // Variables to run harness
    private static final boolean DEBUG = false;
    private static final boolean PART1 = true;
    private static final boolean PART2 = true;
    private static final String FILENAME = "Input.txt";
    // private static final String FILENAME = "Test1.txt";
    private static final String DISPLAY_TEXT = "The solution to part %d is %s and took %d milliseconds%n";

    // Regexes for parsing the input. NAME is 1+ upper case letters, NUM is an
    // integer with an optional leading + or - sign.
    private static final String NAME = "([A-Z]+)";
    private static final String NUM = "([+-]?\\d+)";
    private static final Pattern LOCATION_PATTERN = Pattern
            .compile("^\\s*" + NAME + "\\s+is\\s+at\\s+" + NUM + "\\s*,\\s*" + NUM + "\\s*$");
    private static final Pattern OFFSET_PATTERN = Pattern
            .compile("^\\s*" + NAME + "\\s+is\\s+" + NUM + "\\s*,\\s*" + NUM + "\\s+from\\s+" + NAME + "\\s*$");
    private static final Pattern MIDPOINT_PATTERN = Pattern
            .compile("^\\s*" + NAME + "\\s+is\\s+between\\s+" + NAME + "\\s+and\\s+" + NAME + "\\s*$");

    // Variables for this problem
    List<Instruction> instructions = new ArrayList<>();

    public static HashMap<String, Coordinate> nameToCoordinateMap = new HashMap<>();

    /**
     * *****************************************************************************
     * Constructor. Read the input file and parse it into useful data
     * 
     * @param inputLines
     */
    public Day07(List<String> inputLines) {
        // Parse input here
        for (String line : inputLines) {
            if (DEBUG) {
                System.out.println(line);
            }
            Matcher m;
            if ((m = LOCATION_PATTERN.matcher(line)).matches()) {
                // A is at x,y
                Location loc = new Location(m.group(1), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
                instructions.add(loc);

            } else if ((m = OFFSET_PATTERN.matcher(line)).matches()) {
                // A is x,y from B -> offset from source B to target A
                AbsoluteOffset offset = new AbsoluteOffset(m.group(1), m.group(4), Integer.parseInt(m.group(2)),
                        Integer.parseInt(m.group(3)));
                instructions.add(offset);

                // Also add the reverse offset from A to B
                AbsoluteOffset reverseOffset = new AbsoluteOffset(m.group(4), m.group(1), -Integer.parseInt(m.group(2)),
                        -Integer.parseInt(m.group(3)));
                instructions.add(reverseOffset);

            } else if ((m = MIDPOINT_PATTERN.matcher(line)).matches()) {
                // A is between B and C
                Midpoint midpoint = new Midpoint(m.group(1), m.group(2), m.group(3));
                instructions.add(midpoint);

                // Add reverse reference
                instructions.add(new EqualDistance(m.group(2), m.group(1), m.group(3)));
                instructions.add(new EqualDistance(m.group(3), m.group(1), m.group(2)));
            } else if (!line.isBlank()) {
                throw new IllegalArgumentException("Unrecognised input line: " + line);
            }
        }

    }

    /**
     * *****************************************************************************
     * Solve part 1 of the puzzle
     * 
     * @return solution to part 1
     */
    public String solve1() {

        buildNameToCoordinateMap();

        Coordinate aCoord = nameToCoordinateMap.get("SHOVEL");

        return String.format("%d,%d", aCoord.x(), aCoord.y());

    }

    /**
     * *****************************************************************************
     * Solve part 2 of the puzzle
     * 
     * @return
     */
    public String solve2() {

        /*
         * Part 1 worked rules out one at a time. That gets stuck when names
         * depend on each other in a loop (B needs C, C needs B), and X is
         * behind such a loop. So here we treat every rule as a linear equation
         * and solve them all together with Gaussian elimination.
         *
         * Every Equation has the form:
         *
         *     (coefficient1 * name1) + (coefficient2 * name2) + ... = (cx, cy)
         *
         * x and y use exactly the same coefficients and only the right-hand
         * side differs, so one Equation holds both: cx for x and cy for y.
         *
         * "pivots" is the list of solved-for rows. Each row belongs to one
         * name (its pivot) and has been divided so that the pivot's
         * coefficient is 1, i.e. it reads:
         *
         *     pivotName + (other terms) = (cx, cy)
         *
         * The rule we keep true at all times (the "invariant"):
         * A PIVOT NAME APPEARS IN ITS OWN ROW AND IN NO OTHER ROW.
         * So the other terms in any row are only names that are not pivots
         * (names we can't yet express any other way).
         *
         * At the end, a row with no other terms left reads "pivotName = (cx, cy)",
         * so that name is solved.
         */
        Map<String, Equation> pivots = new LinkedHashMap<>();
        int redundantCount = 0;

        for (Instruction instruction : instructions) {

            // Turn the rule into an equation, e.g. "C is 6,4 from B" becomes
            // C - B = (6, 4)
            Equation equation = toEquation(instruction);

            /*
             * STEP 1: Substitute every name we already have a row for.
             *
             * If the equation has k*N in it, and N's row says
             *     N + (other terms) = c
             * then subtracting k times N's row removes N from the equation and
             * brings in k times "the other terms" in its place. This is the
             * "rewrite N using other names" move from the hand-worked example.
             *
             * Because of the invariant, the names this brings in are never
             * pivots, so one pass over the names that were there at the start
             * is enough. We copy the key set first because we change the map
             * while looping.
             */
            for (String name : new ArrayList<>(equation.terms.keySet())) {
                Equation pivotRow = pivots.get(name);
                Fraction k = equation.terms.get(name);
                if (pivotRow != null && k != null) {
                    equation.subtractMultiple(pivotRow, k);
                }
            }

            /*
             * STEP 2: Does anything unknown remain?
             *
             * If every name cancelled out we are left with "0 = (cx, cy)".
             * - (0, 0): the rule says nothing new, e.g. the reverse offset
             *   "B is -6,-4 from C" after we already have "C is 6,4 from B".
             *   Ignore it.
             * - anything else: the input contradicts itself, e.g. "0 = (5, 0)".
             */
            if (equation.terms.isEmpty()) {
                if (equation.cx.isZero() && equation.cy.isZero()) {
                    redundantCount++;
                    continue;
                }
                throw new IllegalStateException("Contradiction from: " + instruction + " gives 0 = (" + equation.cx
                        + ", " + equation.cy + ")");
            }

            /*
             * STEP 3: Pick a pivot and normalise.
             *
             * Any name left will do; we take the first. Divide the whole
             * equation by that name's coefficient so the pivot has coefficient 1.
             * e.g. 2B - C = 0 becomes B - 1/2 C = 0.
             */
            String pivotName = equation.terms.keySet().iterator().next();
            equation.divideBy(equation.terms.get(pivotName));

            /*
             * STEP 4: Back-substitute into the existing rows.
             *
             * Earlier rows may still mention pivotName (it was a "non-pivot"
             * name until now). To keep the invariant, take it out of all of
             * them the same way as in step 1. This is the step where solved
             * values ripple back, e.g. once we learn C = 12, the row
             * B - 1/2 C = 0 becomes B = 6.
             */
            for (Equation row : pivots.values()) {
                Fraction k = row.terms.get(pivotName);
                if (k != null) {
                    row.subtractMultiple(equation, k);
                }
            }

            pivots.put(pivotName, equation);
        }

        /*
         * Every row with only its own pivot name left is solved. Any name that
         * is not a pivot is "free": nothing in the input pins it down. Any row
         * that still has other names in it can only be described in terms of
         * those free names, so it isn't solved either.
         */
        long solvedCount = pivots.values().stream().filter(Equation::isSolved).count();
        System.out.printf("%d instructions, %d pivot rows, %d solved names, %d redundant instructions%n",
                instructions.size(), pivots.size(), solvedCount, redundantCount);

        // Sanity check: this method should agree with part 1 on SHOVEL.
        System.out.println("SHOVEL is at " + solvedCoordinate(pivots, "SHOVEL"));

        Coordinate x = solvedCoordinate(pivots, "X");
        if (x == null) {
            return "X cannot be determined";
        }
        return String.format("%d,%d", x.x(), x.y());
    }

    /**
     * Get the position of a name from the finished pivot rows, or null if the
     * name can't be determined.
     */
    private Coordinate solvedCoordinate(Map<String, Equation> pivots, String name) {
        Equation row = pivots.get(name);
        if (row == null || !row.isSolved()) {
            return null;
        }
        // The answer should be a whole number. If it isn't, something is wrong
        // and it's better to stop than to round.
        return new Coordinate(Math.toIntExact(row.cx.toLongExact()), Math.toIntExact(row.cy.toLongExact()));
    }

    /**
     * Turn an instruction into a linear equation with every unknown on the
     * left-hand side.
     *
     * The reverse instructions (reverse AbsoluteOffset and EqualDistance)
     * produce equations that are just rearrangements of the forward ones, so
     * they are later found to be redundant in step 2. They are harmless, and
     * this way we don't need to work out which instructions were added in
     * reverse.
     */
    private static Equation toEquation(Instruction instruction) {
        Equation eq = new Equation();
        switch (instruction) {
            // A is at x,y -> A = (x, y)
            case Location loc -> {
                eq.addTerm(loc.name(), Fraction.of(1));
                eq.cx = Fraction.of(loc.x());
                eq.cy = Fraction.of(loc.y());
            }
            // A is x,y from B -> A = B + (x, y) -> A - B = (x, y)
            case AbsoluteOffset offset -> {
                eq.addTerm(offset.name(), Fraction.of(1));
                eq.addTerm(offset.sourceName(), Fraction.of(-1));
                eq.cx = Fraction.of(offset.x());
                eq.cy = Fraction.of(offset.y());
            }
            // A is between B and C -> A = (B + C) / 2 -> 2A - B - C = 0
            case Midpoint midpoint -> {
                eq.addTerm(midpoint.name(), Fraction.of(2));
                eq.addTerm(midpoint.name1(), Fraction.of(-1));
                eq.addTerm(midpoint.name2(), Fraction.of(-1));
            }
            // A = 2M - B (M = name1 is the midpoint, B = name2 the far end)
            // -> A - 2M + B = 0
            case EqualDistance equalDistance -> {
                eq.addTerm(equalDistance.name(), Fraction.of(1));
                eq.addTerm(equalDistance.name1(), Fraction.of(-2));
                eq.addTerm(equalDistance.name2(), Fraction.of(1));
            }
        }
        return eq;
    }

    /*
     * *****************************************************************************
     * Other methods
     */



    private void buildNameToCoordinateMap() {
        nameToCoordinateMap.clear();
        // Keep adding things until we can't add any more. This is a bit brute force but
        // it works.
        boolean dataChanged = false;
        do {
            dataChanged = processInstructions();
        } while (dataChanged);
    }

    /**
     * One pass over every instruction, calculating any position that is not yet
     * known but now can be.
     *
     * @return true if at least one new position was added
     */
    private boolean processInstructions() {
        boolean recordAdded = false;
        for (Instruction instruction : instructions) {
            if (!nameToCoordinateMap.containsKey(instruction.name()) && instruction.canCalculate()) {
                nameToCoordinateMap.put(instruction.name(), instruction.getCoordinate());
                recordAdded = true;
            }
        }
        return recordAdded;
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
                .readAllLines(Paths.get(Objects.requireNonNull(Day07.class.getResource(FILENAME)).toURI()));

        Day07 dayObject = new Day07(lines);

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

    /**
     * A rule that can give the position of one named point (name()) once the
     * points it relies on are known.
     */
    public sealed interface Instruction permits Location, AbsoluteOffset, Midpoint, EqualDistance {
        String name();

        boolean canCalculate();

        Coordinate getCoordinate();
    }

    public record Location(String name, int x, int y) implements Instruction {

        @Override
        public boolean canCalculate() {
            return true;
        }

        @Override
        public Coordinate getCoordinate() {
            return new Coordinate(x, y);
        }

        @Override
        public String toString() {
            return String.format("%s is at (%d,%d)", name, x, y);
        }
    }

    public record AbsoluteOffset(String name, String sourceName, int x, int y) implements Instruction {

        @Override
        public boolean canCalculate() {
            return nameToCoordinateMap.containsKey(sourceName);
        }

        @Override
        public Coordinate getCoordinate() {
            Coordinate sourceCoord = nameToCoordinateMap.get(sourceName);
            return new Coordinate(sourceCoord.x() + x, sourceCoord.y() + y);
        }

        @Override
        public String toString() {
            return String.format("%s is (%d,%d) from %s", name, x, y, sourceName);
        }
    }

    /**
     * The reverse of a Midpoint. If M is between A and B, then once we know M
     * and B we can calculate A:
     * A = M - (B - M) = 2*M - B
     * We create 2 of this record, one for A and one for B, so we only have to
     * worry about calculating one at a time.
     *
     * name is the point being calculated (A), name1 is the midpoint (M) and
     * name2 is the far end (B).
     */
    public record EqualDistance(String name, String name1, String name2) implements Instruction {

        @Override
        public boolean canCalculate() {
            return nameToCoordinateMap.containsKey(name1) && nameToCoordinateMap.containsKey(name2);
        }

        @Override
        public Coordinate getCoordinate() {
            Coordinate mid = nameToCoordinateMap.get(name1);
            Coordinate other = nameToCoordinateMap.get(name2);
            return new Coordinate(2 * mid.x() - other.x(), 2 * mid.y() - other.y());
        }

        @Override
        public String toString() {
            return String.format("%s is the far end from %s through midpoint %s", name, name2, name1);
        }
    }

    public record Midpoint(String name, String name1, String name2) implements Instruction {

        @Override
        public boolean canCalculate() {
            return nameToCoordinateMap.containsKey(name1) && nameToCoordinateMap.containsKey(name2);
        }

        @Override
        public Coordinate getCoordinate() {
            Coordinate coord1 = nameToCoordinateMap.get(name1);
            Coordinate coord2 = nameToCoordinateMap.get(name2);
            return new Coordinate((coord1.x() + coord2.x()) / 2, (coord1.y() + coord2.y()) / 2);
        }

        @Override
        public String toString() {
            return String.format("%s is between %s and %s", name, name1, name2);
        }
    }

    public record Coordinate(int x, int y) {
        @Override
        public String toString() {
            return String.format("(%d,%d)", x, y);
        }
    }

    /**
     * An exact fraction num/den. Used instead of double so that "is this
     * exactly zero?" checks are reliable: with doubles, 1/3 + 1/3 + 1/3 - 1
     * may not be exactly 0.
     *
     * Always stored in lowest terms with a positive denominator, so equal
     * values are equal records (2/4 and -1/-2 are both stored as 1/2).
     * The arithmetic uses the *Exact methods so overflow throws an exception
     * rather than silently giving a wrong answer.
     */
    public record Fraction(long num, long den) {

        // Compact constructor: runs before the fields are set, so we can tidy
        // the values up here.
        public Fraction {
            if (den == 0) {
                throw new ArithmeticException("Zero denominator");
            }
            if (den < 0) { // keep the sign on the numerator
                num = Math.negateExact(num);
                den = Math.negateExact(den);
            }
            long g = gcd(Math.abs(num), den); // gcd(0, den) = den, so 0 becomes 0/1
            num /= g;
            den /= g;
        }

        public static Fraction of(long n) {
            return new Fraction(n, 1);
        }

        private static long gcd(long a, long b) {
            while (b != 0) {
                long t = a % b;
                a = b;
                b = t;
            }
            return a;
        }

        public Fraction add(Fraction o) {
            // a/b + c/d = (ad + cb) / bd
            return new Fraction(Math.addExact(Math.multiplyExact(num, o.den), Math.multiplyExact(o.num, den)),
                    Math.multiplyExact(den, o.den));
        }

        public Fraction subtract(Fraction o) {
            return add(o.negate());
        }

        public Fraction multiply(Fraction o) {
            return new Fraction(Math.multiplyExact(num, o.num), Math.multiplyExact(den, o.den));
        }

        public Fraction divide(Fraction o) {
            // Dividing by c/d is multiplying by d/c
            return multiply(new Fraction(o.den, o.num));
        }

        public Fraction negate() {
            return new Fraction(Math.negateExact(num), den);
        }

        public boolean isZero() {
            return num == 0;
        }

        /** The value as a long, or an exception if it isn't a whole number. */
        public long toLongExact() {
            if (den != 1) {
                throw new ArithmeticException(this + " is not a whole number");
            }
            return num;
        }

        @Override
        public String toString() {
            return den == 1 ? Long.toString(num) : num + "/" + den;
        }
    }

    /**
     * One linear equation:
     *
     * (coefficient * name) + (coefficient * name) + ... = (cx, cy)
     *
     * terms maps each name to its coefficient. A name whose coefficient
     * becomes zero is removed from the map, so "terms is empty" means "no
     * unknowns left". This is a class rather than a record because elimination
     * changes it in place.
     */
    private static final class Equation {
        // LinkedHashMap keeps the insertion order, so the run is the same every
        // time (with a HashMap the pivot choice could change between runs).
        final Map<String, Fraction> terms = new LinkedHashMap<>();
        Fraction cx = Fraction.of(0);
        Fraction cy = Fraction.of(0);

        /** Add coefficient*name, combining with any term already there. */
        void addTerm(String name, Fraction coefficient) {
            // merge adds to an existing value; returning null removes the entry
            terms.merge(name, coefficient, (a, b) -> {
                Fraction sum = a.add(b);
                return sum.isZero() ? null : sum;
            });
        }

        /** this = this - k * other. Both sides of the equation, all terms. */
        void subtractMultiple(Equation other, Fraction k) {
            for (Map.Entry<String, Fraction> e : other.terms.entrySet()) {
                addTerm(e.getKey(), e.getValue().multiply(k).negate());
            }
            cx = cx.subtract(other.cx.multiply(k));
            cy = cy.subtract(other.cy.multiply(k));
        }

        /** Divide both sides by f. */
        void divideBy(Fraction f) {
            terms.replaceAll((_, v) -> v.divide(f));
            cx = cx.divide(f);
            cy = cy.divide(f);
        }

        /** Only one name left (the pivot itself), so "name = (cx, cy)". */
        boolean isSolved() {
            return terms.size() == 1;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            terms.forEach((name, c) -> sb.append(c).append('*').append(name).append(' '));
            return sb + "= (" + cx + ", " + cy + ")";
        }
    }
}
