package day06;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import common.Location;
import common.Offset;


/**
 * To solve https://adventofcode.com/2026/day/6
 * Solutions:
 * 
 * 
 * 
 * 
 * @author mat
 * 
 *         Part 1: 600
 *         Part 2: 44,52
 * 
 * 
 */
public class Day06 {
    // Variables to run harness
    private static final boolean DEBUG = false;
    private static final boolean PART1 = true;
    private static final boolean PART2 = true;
    private static final String FILENAME = "Input.txt";
    // private static final String FILENAME = "Test1.txt";
    // private static final String FILENAME = "Test2.txt";
    private static final String DISPLAY_TEXT = "The solution to part %d is %s and took %d milliseconds%n";

    // Variables for this problem
    private Map<Integer, Light> lightConnections = new HashMap<>();
    private GridSolution gridSolution = null;
    private boolean connectionsBuilt = false;
    private boolean gridBuilt = false;
    private int gridSize = 0;

    /**
     * *****************************************************************************
     * Constructor. Read the input file and parse it into useful data
     * 
     * @param inputLines
     */
    public Day06(List<String> inputLines) {
        // Parse input here
        for (String line : inputLines) {
            // Parse each line and populate lightConnections
            String[] parts = line.split("-");
            Integer lightId = Integer.parseInt(parts[0]);
            List<String> connectionsString = List.of(parts[1].split(","));
            Set<Integer> connections = connectionsString.stream().map(Integer::parseInt)
                    .collect(Collectors.toCollection(HashSet::new));
            lightConnections.put(lightId, new Light(lightId, connections));
        }
    }

    /**
     * *****************************************************************************
     * Solve part 1 of the puzzle
     * 
     * @return solution to part 1
     */
    public String solve1() {
        ensureGridBuilt();

        int middleLight = gridSolution.getLightAtPosition(gridSize / 2, gridSize / 2);

        return String.valueOf(middleLight);
    }

    /**
     * *****************************************************************************
     * Solve part 2 of the puzzle
     * 
     * @return
     */
    public String solve2() {

        // Does nothing if part 1 has already built the grid
        ensureGridBuilt();

        // Somewhere to store the positions of things as they are not in a file.
        Location[] checkPositions = null;
        int targetLightId = 0;
        // Note checkPositions[0] has light with id of 1, checkPositions[1] is light with id of 2 and so on
        if (FILENAME.equals("Test1.txt")) {
            checkPositions = new Location[] {
                    new Location(11, 20),
                    new Location(10, 22),
                    new Location(12, 20)
            };
            targetLightId = 7;
        } else if (FILENAME.equals("Input.txt")) {
            checkPositions = new Location[] {
                    new Location(47, 30),
                    new Location(29, 59),
                    new Location(56, 35)
            };
            targetLightId = 2026;
        } else {
            System.err.printf("No positions for %s%n", FILENAME);
            System.exit(1);
        }

        // This could be done as simple algebra, there are 3 unknowns and 3 points
        // given, so we could just do that.
        
        // Try all 8 possible rotation and flip combinations and see which one fits.  This assumes
        // that there is no scaling.
        GridSolution rotated = gridSolution;
        for (int rotation = 0; rotation < 4; rotation++) {
            GridSolution candidate = rotated;
            for (int flip = 0; flip < 2; flip++) {
                // See if this orientation can be shifted onto the known positions
                Offset offset = findOffset(candidate, checkPositions);

                // A non-null offset means it fits, so shift the target light by the same amount
                if (offset != null) {
                    Location answer = candidate.getLightPosition(targetLightId).addOffset(offset);
                    return String.format("%d,%d", answer.col(), answer.row());
                }

                candidate = candidate.flipVertically();
            }
            rotated = rotated.rotate90CW();
        }

        return "Not found";

    }

    /*
     * *****************************************************************************
     * Other methods
     */

    /**
     * Build the grid solution if it has not been built yet, so either part can
     * be run on its own or both can be run one after the other.
     */
    private void ensureGridBuilt() {
        if (gridSolution != null) {
            return;
        }

        // Make all of the connections both ways.  This may create new points.
        buildAllConnections();

        // Somewhere to hold the solution
        gridSolution = new GridSolution(gridSize);

        // Calculate the position of everything
        buildAGridSolution(gridSize);
    }

    /**
     * Work out whether a grid, as currently oriented, can be shifted so that its
     * lights land on the known positions. Only shifting is tried here; rotating and
     * flipping are handled by the caller.
     *
     * checkPositions[i] is the known position of light i + 1, so checkPositions[0]
     * is light 1, checkPositions[1] is light 2, and so on.
     *
     * @param grid           the grid orientation to test
     * @param checkPositions the known positions of lights 1, 2, 3, ...
     * @return the offset to add to a grid position to get the real position, or
     *         null if this orientation does not fit
     */
    private Offset findOffset(GridSolution grid, Location[] checkPositions) {
        // Light 1 always fits, so use it to work out the offset
        Offset offset = grid.getLightPosition(1).deltaToLocation(checkPositions[0]);

        // Every other light must land on its known position with the same offset
        for (int i = 1; i < checkPositions.length; i++) {
            if (!grid.getLightPosition(i + 1).addOffset(offset).equals(checkPositions[i])) {
                return null;
            }
        }
        return offset;
    }

    private void buildAllConnections() {
        if (connectionsBuilt) {
            return;
        }

        for (Integer lightId : new ArrayList<>(lightConnections.keySet())) {
            Set<Integer> connections = lightConnections.get(lightId).unallocatedConnections;
            for (Integer connectedLight : connections) {
                lightConnections
                        .computeIfAbsent(connectedLight, k -> new Light(connectedLight, new HashSet<>()))
                        .addUnallocatedConnection(lightId);
            }
        }

        // Now count all the connections before we start using them
        lightConnections.values().forEach(Light::freezeConnectionCount);

        // Calculate the grid size assuming a fully populated square
        gridSize = (int) Math.sqrt(lightConnections.size());
        connectionsBuilt = true;
    }

    
    /**
     * Consider the following grid:
     * ABC
     * DEF
     * GHI
     * 
     * The nested switch statements below reference the pieces that they are
     * trying to identify.
     * 
     * @param gridSize
     */
    private void buildAGridSolution(int gridSize) {
        if (gridBuilt) {
            return;
        }

        // Find a corner to start from. A corner only has 2 connections
        int corner = getCornerLight();

        // Just fill in the corner to get things started - Part "A"
        Light cornerLight = lightConnections.get(corner);
        List<Integer> cornerConnections = cornerLight.getUnallocatedConnections();
        cornerLight.setEast(cornerConnections.get(0));
        cornerLight.setSouth(cornerConnections.get(1));

        // Start at 0,0 processing each light in turn, filling in the grid and setting the x,y positions of each light
        int currentLightId = -1;
        int nextRowStartId = corner;
        for (int row = 0; row < gridSize; row++) {
            currentLightId = nextRowStartId;
            for (int col = 0; col < gridSize; col++) {
                Light currentLight = lightConnections.get(currentLightId);
                for (Integer connection : currentLight.getUnallocatedConnections()) {
                    if (DEBUG) System.out.printf("Processing light %d, connection %d%n", currentLightId, connection);
                    Light connectedLight = lightConnections.get(connection);

                    switch (currentLight.getConnectionCount()) {
                        case 1:
                            System.out.printf("Should never happen%n");
                            System.exit(1);
                            break;
                        case 2:
                            // Corner
                            if (DEBUG) System.out.println("Processing corner light " + currentLight);
                            if (currentLight.getWest() != -1) {
                                // Must be top right corner - Part "C"
                                currentLight.setSouth(connection);
                            } else {
                                // Must be bottom left corner - Part "G"
                                currentLight.setEast(connection);
                            }
                            break;
                        case 3:
                            if (DEBUG) System.out.println("Processing edge light " + currentLight);
                            // Edge - we need to work out if the connected light is

                            if (connectedLight.getConnectionCount() == 4) {
                                // Connection is a middle bit.
                                if (row == 0) {
                                    // First row - Part "B"
                                    currentLight.setSouth(connection);
                                } else if (row == gridSize -1) {
                                    // Last row - Part "H"
                                    currentLight.setNorth(connection);
                                } else {
                                    // Other row edge - Part "F"
                                    currentLight.setEast(connection);
                                }

                            } else if (connectedLight.getConnectionCount() == 3) {
                                // Connection is another edge bit
                                if (row == 0) {
                                    currentLight.setEast(connection);
                                } else if (row == gridSize -1) {
                                    currentLight.setEast(connection);
                                } else {
                                    currentLight.setSouth(connection);
                                }

                                
                            } else if (connectedLight.getConnectionCount() == 2) {
                                // Connection is a corner bit -
                                if (row == 0) {
                                    currentLight.setEast(connection);
                                } else if (row == gridSize -1) {
                                    currentLight.setEast(connection);
                                } else {
                                    currentLight.setSouth(connection);
                                }
                                
                            } else {
                                System.out.printf("Unexpected connection state for light %d with %d connections%n",
                                        currentLightId, connectedLight.getConnectionCount());
                            }
                            break;
                        case 4:
                            // Inner block
                            if (DEBUG) System.out.println("Processing inner block light " + currentLight);
                            if (connectedLight.getNorth() != -1) {
                                currentLight.setEast(connection);
                            } else {
                                currentLight.setSouth(connection);
                            }

                            break;
                        default:
                            System.out.printf("Unexpected connection count for light %d: %d%n", currentLightId,
                                    currentLight.getConnectionCount());
                            System.exit(1);
                            break;
                    }
                }

                gridSolution.setLightAtPosition(col, row, currentLightId);
                currentLight.setXPos(col);
                currentLight.setYPos(row);

                if (col == 0) {
                    nextRowStartId = currentLight.getSouth();
                }
                currentLightId = currentLight.getEast();
            }
        }

        gridBuilt = true;
    }



    /**
     * Just find a corner, any corner, we can then build from there.
     * @return
     */
    private int getCornerLight() {
        for (Integer lightId : lightConnections.keySet()) {
            if (lightConnections.get(lightId).getConnectionCount() == 2) {
                return lightId;
            }
        }
        return -1; // No corner found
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
                .readAllLines(Paths.get(Objects.requireNonNull(Day06.class.getResource(FILENAME)).toURI()));

        Day06 dayObject = new Day06(lines);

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
     * A possible solution to the grid.  This can be accessed using the light number or
     * X and Y coordinates.
     * GridSolution
     */
    private class GridSolution {
        int grid[][] = null;
        int gridSize = 0;
        HashMap<Integer, Location> lightPositions = new HashMap<>();

        public GridSolution(int gridSize) {
            this.grid = new int[gridSize][gridSize];
            this.gridSize = gridSize;
        }

        public void setLightAtPosition(int x, int y, int lightId) {
            this.grid[x][y] = lightId;
            lightPositions.put(lightId, new Location(x, y));
        }

        public int getLightAtPosition(int x, int y) {
            return this.grid[x][y];
        }

        public Location getLightPosition(int lightId) {
            return lightPositions.get(lightId);
        }

        /**
         * Rotate the grid 90 degrees clockwise and return a new object.
         */
        private GridSolution rotate90CW() {
            GridSolution newGrid = new GridSolution(gridSize);
            // grid is indexed [x][y]; clockwise rotation moves (x, y) to (gridSize - 1 - y, x)
            for (int x = 0; x < gridSize; x++) {
                for (int y = 0; y < gridSize; y++) {
                    newGrid.setLightAtPosition(gridSize - 1 - y, x, grid[x][y]);
                    // newGrid[gridSize - 1 - y][x] = grid[x][y];
                }
            }
            return newGrid;
        }



        /**
         * Flip the grid around a vertical line running through the center of the square.
         * Return a new object.
         */
        private GridSolution flipVertically() {
            GridSolution newGrid = new GridSolution(gridSize);
            // grid is indexed [x][y], so mirror the x coordinate and keep y the same
            for (int x = 0; x < gridSize; x++) {
                for (int y = 0; y < gridSize; y++) {
                    newGrid.setLightAtPosition(gridSize - 1 - x, y, grid[x][y]);
                    // newGrid[gridSize - 1 - x][y] = grid[x][y];
                }
            }
            return newGrid;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int row = 0; row < grid.length; row++) {
                for (int col = 0; col < grid[row].length; col++) {
                    sb.append(String.format("%3d ", grid[col][row]));
                }
                sb.append("\n");
            }
            return sb.toString();
        }
    }

    /**
     * Initially takes a light number, to which can be added its unallocated connections.  As the processing
     * continues the North, South, East and West connections are identified and they are removed from
     * the unallocated connections.
     * 
     * Light
     */
    private class Light {
        int id;
        // A connection in each direction, -1 if no connection
        int north, south, east, west;
        // A list of connections that have not yet been allocated to a direction
        Set<Integer> unallocatedConnections = null;
        int connectionCount = 0;
        int xPos=0, yPos=0;

        public Light(int id) {
            this.id = id;
            this.north = this.south = this.east = this.west = -1;
        }

        public Light(int id, Set<Integer> connections) {
            this(id);
            this.unallocatedConnections = connections;
        }

        public void addUnallocatedConnection(int connection) {
            this.unallocatedConnections.add(connection);
        }

        public void freezeConnectionCount() {
            this.connectionCount = this.unallocatedConnections.size();
        }

        public int getConnectionCount() {
            return connectionCount;
        }

        public Light setNorth(int north) {
            this.north = north;
            unallocatedConnections.remove(north);
            if (lightConnections.get(north).getSouth() == -1) {
                lightConnections.get(north).setSouth(this.id);
            }
            return this;
        }

        public Light setSouth(int south) {
            this.south = south;
            unallocatedConnections.remove(south);
            if (lightConnections.get(south).getNorth() == -1) {
                lightConnections.get(south).setNorth(this.id);
            }
            return this;
        }

        public Light setEast(int east) {
            this.east = east;
            unallocatedConnections.remove(east);
            if (lightConnections.get(east).getWest() == -1) {
                lightConnections.get(east).setWest(this.id);
            }
            return this;
        }

        public Light setWest(int west) {
            this.west = west;
            unallocatedConnections.remove(west);
            if (lightConnections.get(west).getEast() == -1) {
                lightConnections.get(west).setEast(this.id);
            }
            return this;
        }

        public int getNorth() {
            return north;
        }

        public int getSouth() {
            return south;
        }

        public int getEast() {
            return east;
        }

        public int getWest() {
            return west;
        }

        public List<Integer> getUnallocatedConnections() {
            return new ArrayList<>(unallocatedConnections);
        }

        public void setXPos(int xPos) {
            this.xPos = xPos;
        }

        public void setYPos(int yPos) {
            this.yPos = yPos;
        }
        @Override
        public String toString() {
            return "Light{" +
                    "id=" + id +
                    ", north=" + north +
                    ", south=" + south +
                    ", east=" + east +
                    ", west=" + west +
                    ", unallocatedConnections=" + unallocatedConnections +
                    ", connectionCount=" + connectionCount +
                    '}';
        }
    }
    
}
