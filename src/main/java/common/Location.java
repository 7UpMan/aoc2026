package common;

/**
 * A position on a 2D grid, given as a column (x) and a row (y). Locations can't be
 * changed once created; the methods that move a location return a new one.
 *
 * @param col the column, or x coordinate
 * @param row the row, or y coordinate
 */
public record Location(int col, int row) implements Comparable<Location> {

    /**
     * Create a new Location at the same position as another one.
     *
     * @param location Location to copy
     */
    public Location(Location location) {
        this(location.col(), location.row());
    }

    @Override
    public String toString() {
        return String.format("[X: %d, Y: %d]", col, row);
    }

    /**
     * Returns a new Location that is the current Location with the Offset added.
     *
     * @param offset Offset to add
     * @return Location
     */
    public Location addOffset(Offset offset) {
        return new Location(col + offset.colDelta(), row + offset.rowDelta());
    }

    /**
     * Returns a new Location that is the current Location with the Offset
     * subtracted.
     *
     * @param offset Offset to subtract
     * @return Location
     */
    public Location subtractOffset(Offset offset) {
        return new Location(col - offset.colDelta(), row - offset.rowDelta());
    }

    /**
     * Orders by column first, then by row.
     */
    @Override
    public int compareTo(Location o) {
        return col == o.col() ? Integer.compare(row, o.row()) : Integer.compare(col, o.col());
    }

    /**
     * Returns a new Location that is the current Location with the provided
     * deltas added.
     *
     * @param colDelta Column delta to add
     * @param rowDelta Row delta to add
     * @return Location
     */
    public Location addOffset(int colDelta, int rowDelta) {
        return new Location(col + colDelta, row + rowDelta);
    }

    /**
     * Returns the Offset that moves the current Location to the provided one, so
     * that this.addOffset(result) equals otherLocation.
     *
     * @param otherLocation Target location
     * @return Offset
     */
    public Offset deltaToLocation(Location otherLocation) {
        return new Offset(
                otherLocation.col() - col(),
                otherLocation.row() - row());
    }

}
