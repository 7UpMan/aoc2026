package common;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A fixed-size 2D grid of characters, typically built from the lines of a puzzle
 * input. Positions are always given as column first, then row, and are stored
 * internally as matrix[col][row].
 */
public class CharMatrix {
    private int maxRows = 0;
    private int maxCols = 0;
    private char[][] matrix = null;

    /**
     * Create an empty matrix of the given size. Note the order: columns first.
     *
     * @param cols number of columns
     * @param rows number of rows
     */
    public CharMatrix(int cols, int rows) {
        maxRows = rows;
        maxCols = cols;
        matrix = new char[maxCols][maxRows];
    }

    /**
     * Create a matrix from input lines, one line per row. The width is taken from
     * the first line, so every line is expected to be the same length.
     *
     * @param inputLines lines of the puzzle input
     */
    public CharMatrix(List<String> inputLines) {
        maxRows = inputLines.size();
        maxCols = inputLines.isEmpty() ? 0 : inputLines.get(0).length();
        matrix = new char[maxCols][maxRows];
        for (int row = 0; row < maxRows; row++) {
            for (int col = 0; col < maxCols; col++) {
                matrix[col][row] = inputLines.get(row).charAt(col);
            }
        }
    }

    /**
     * Get the character at the specified location. There is no bounds check, so
     * an ArrayIndexOutOfBoundsException is thrown if the location is outside the
     * matrix.
     *
     * @param col
     * @param row
     * @return char
     */
    public char get(int col, int row) {
        return matrix[col][row];
    }

    
    /** 
     * Get the character at the specified location. There is no bounds check.
     *
     * @param location
     * @return char
     */
    public char get(Location location) {
        return get(location.col(), location.row());
    }

    /**
     * Get the character at the specified location, but if the location is outside of the matrix
     * then return the provided errorChar.
     * @param location
     * @param errorChar char to return if the location is outside the matrix
     * @return the char at the location, or errorChar
     */
    public char getBoundsCheck(Location location, char errorChar) {
        int col = location.col();
        int row = location.row();

        if (row < 0 || row >= maxRows || col < 0 || col >= maxCols) {
            // Outside bounds, so return the error char
            return errorChar;
        } else {
            // All ok so return the char
            return get(col, row);
        }
    }

    /**
     * Get the character at the specified location, but if the location is outside of the matrix
     * then return the provided errorChar.
     * @param col
     * @param row
     * @param errorChar char to return if the location is outside the matrix
     * @return the char at the location, or errorChar
     */
    public char getBoundsCheck(int col, int row, char errorChar) {
        if (row < 0 || row >= maxRows || col < 0 || col >= maxCols) {
            // Outside bounds, so return the error char
            return errorChar;
        } else {
            // All ok so return the char
            return get(col, row);
        }
    }

    /**
     * Get the character at the specified location, throwing an exception
     * with a descriptive message if the location is outside of the matrix.
     *
     * @param col
     * @param row
     * @return char
     * @throws IndexOutOfBoundsException if col or row is outside the matrix
     */
    public char getChecked(int col, int row) {
        if (row < 0 || row >= maxRows || col < 0 || col >= maxCols) {
            throw new IndexOutOfBoundsException(String.format(
                    "Location (col=%d, row=%d) is outside matrix of %d cols x %d rows",
                    col, row, maxCols, maxRows));
        }
        return get(col, row);
    }

    /**
     * Get the character at the specified location, throwing an exception
     * with a descriptive message if the location is outside of the matrix.
     *
     * @param location
     * @return char
     * @throws IndexOutOfBoundsException if the location is outside the matrix
     */
    public char getChecked(Location location) {
        return getChecked(location.col(), location.row());
    }

    /**
     * Set the character at the specified location to the given
     * character. There is no bounds check.
     *
     * @param col
     * @param row
     * @param theChar
     */
    public void set(int col, int row, char theChar) {
        matrix[col][row] = theChar;
    }

    
    /** 
     * Set the character at the specified location to the given
     * character. There is no bounds check.
     *
     * @param location
     * @param theChar
     */
    public void set(Location location, char theChar) {
        set(location.col(), location.row(), theChar);
    }

    
    /** 
     * Set the specified location to have the specified char. If the location is outside of the matrix
     * then ignore the request, but don't throw an error.
     * @param col Target col
     * @param row Target row
     * @param theChar Char to store
     * @return boolean true if the data was stored (i.e. within bounds), false if outside of bounds.
     */
    public boolean setBoundsCheck(int col, int row, char theChar) {
        if (row < 0 || row >= maxRows || col < 0 || col >= maxCols) {
            // Do nothing as outside bounds
            return false;
        } else {
            // All ok so make assignment
            set(col, row, theChar);
            return true;
        }
    }

    
    /** 
     * Set the specified location to have the specified char. If the location is outside of the matrix
     * then ignore the request, but don't throw an error.
     * @param location Target location
     * @param theChar Char to store
     * @return boolean true if the data was stored (i.e. within bounds), false if outside of bounds.
     */
    public boolean setBoundsCheck(Location location, char theChar) {
        return setBoundsCheck(location.col(), location.row(), theChar);
    }

    /**
     * Check to see if the provided location is valid within the matrix.
     * @param location
     * @return true if the location is inside the matrix
     */
    public boolean isLocationValid(Location location) {
        return !(location.row() < 0 || location.row() >= maxRows || 
        location.col() < 0 || location.col() >= maxCols);
    }


    /**
     * Set the specified row to the provided char array. Any characters beyond
     * the width of the matrix are ignored, and if the array is shorter than the
     * row then the rest of the row is left unchanged.
     * @param row
     * @param newRow
     */
    public void setRow(int row, char[] newRow) {
        for(int col=0; col<Math.min(newRow.length, maxCols); col++) {
            matrix[col][row] = newRow[col];
        }

    }

    /**
     * Parse the provided String into the specified row of the matrix.
     * @param row
     * @param s
     */
    public void parseRow(int row, String s) {
        setRow(row, s.toCharArray());
    }
    
    
    /**
     * Get the number of rows.
     * @return int
     */
    public int getRows() {
        return maxRows;
    }

    
    /** 
     * Get the number of columns.
     * @return int
     */
    public int getCols() {
        return maxCols;
    }

    /**
     * Get the specified row as a String.
     *
     * @param row
     * @return String
     */
    public String getRow(int row) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0 ; i < maxCols ; i++) {
            sb.append(matrix[i][row]);
        }

        return sb.toString();

    }

    /**
     * Returns a Set of all the different characters within the matrix. You can
     * provide a Set of characters to ignore within the data.
     * 
     * @param skipList A Set that contains a list of Characters to skip (probably
     *                 the '.' character)
     * @return Set<Character> The characters found in the matrix, excluding any in the skipList.
     */
    public Set<Character> getUniqueChars(Set<Character> skipList) {
        HashSet<Character> charactersUsed = new HashSet<>();
        for (int row = 0; row < maxRows; row++) {
            for (int col = 0; col < maxCols; col++) {
                char theChar = matrix[col][row];

                if (skipList.contains(theChar)) {
                    // Do nothing
                } else {
                    charactersUsed.add(theChar);
                }
            }
        }
        return charactersUsed;
    }

    /**
     * The whole matrix as text, one row per line.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (int row = 0; row < maxRows; row++) {
            for (int col = 0; col < maxCols; col++) {
                sb.append(matrix[col][row]);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /**
     * Fill the matrix with the provided char.
     * 
     * @param theChar
     * 
     */
    public void fill(char theChar) {
        for (int row = 0; row < maxRows; row++) {
            for (int col = 0; col < maxCols; col++) {
                matrix[col][row] = theChar;
            }
        }
    }

    /**
     * Count how many times the provided character appears in the matrix.
     *
     * @param theChar
     * @return int
     */
    public int countChar(char theChar) {
        int count=0;
        for (int row = 0; row < maxRows; row++) {
            for (int col = 0; col < maxCols; col++) {
                if(matrix[col][row] == theChar) {
                    count++;
                }
            }
        }
        return count;
    }


    /**
     * Provide a List of all the Locations that hold the provided character.
     *
     * @param theChar
     * @return List<Location>
     */
    public List<Location> getAllLocations(char theChar) {
        ArrayList<Location> locations = new ArrayList<>();

        for (int row = 0; row < maxRows; row++) {
            for (int col = 0; col < maxCols; col++) {
                if (matrix[col][row] == theChar) {
                    locations.add(new Location(col, row));
                }
            }
        }
        return locations;
    }

    
    /** 
     * Provide the unique Location that holds the provided character.
     * There must be exactly one such location otherwise the program
     * will exit with an error.
     * 
     * @param theChar
     * @return Location
     */
    public Location getUniqCharLocation(char theChar) {
        ArrayList<Location> locations = new ArrayList<>();

        for (int row = 0; row < maxRows; row++) {
            for (int col = 0; col < maxCols; col++) {
                if (matrix[col][row] == theChar) {
                    locations.add(new Location(col, row));
                }
            }
        }
        
        if (locations.size() != 1) {
            System.err.printf("Only expecting 1 occurrence of %c, got %d.  Stopping!!%n", theChar, locations.size());
            System.exit(1);
        }
        return locations.get(0);
    }

    /**
     * Make an independent copy of the matrix, so changes to the copy do not
     * affect the original.
     */
    @Override
    public CharMatrix clone() {
        CharMatrix newMatrix = new CharMatrix(maxCols, maxRows);
        for (int row = 0; row < maxRows; row++) {
            for (int col = 0; col < maxCols; col++) {
                newMatrix.set(col, row, this.get(col, row));
            }
        }
        return newMatrix;
    }

}
