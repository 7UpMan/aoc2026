package common;

/**
 * A movement on a 2D grid, given as a change in column (x) and a change in row (y).
 * Add it to a Location to get a new Location. Offsets can't be changed once
 * created; the methods that change an offset return a new one.
 *
 * @param colDelta the change in column, or x
 * @param rowDelta the change in row, or y
 */
public record Offset(int colDelta, int rowDelta) implements Comparable<Offset> {

    /**
     * Check whether this Offset doesn't move anywhere.
     *
     * @return true if both deltas are zero
     */
    public boolean isSizeZero() {
        return (colDelta == 0 && rowDelta == 0);
    }

    /**
     * Get a new Offset with the provided deltas added.
     *
     * @param colAdd Column delta to add
     * @param rowAdd Row delta to add
     * @return Offset
     */
    public Offset getAdded(int colAdd, int rowAdd) {
        return new Offset(colDelta + colAdd, rowDelta + rowAdd);
    }

    /**
     * Get a new Offset with the provided deltas subtracted.
     *
     * @param colSubtract Column delta to subtract
     * @param rowSubtract Row delta to subtract
     * @return Offset
     */
    public Offset getSubtracted(int colSubtract, int rowSubtract) {
        return new Offset(colDelta - colSubtract, rowDelta - rowSubtract);
    }

    /**
     * Get a new Offset pointing in the opposite direction.
     *
     * @return Offset
     */
    public Offset getInverse() {
        return new Offset(colDelta * -1, rowDelta * -1);
    }

    /**
     * Get the size of the offset, defined as the sum of the absolute values of the
     * column and row deltas (the Manhattan distance).
     *
     * @return int
     */
    public int getSize() {
        return Math.abs(colDelta) + Math.abs(rowDelta);
    }

    @Override
    public String toString() {
        return String.format("[X: %d, Y: %d]", colDelta, rowDelta);
    }

    /**
     * Orders by column delta first, then by row delta.
     */
    @Override
    public int compareTo(Offset o) {
        return colDelta == o.colDelta() ? Integer.compare(rowDelta, o.rowDelta())
                : Integer.compare(colDelta, o.colDelta());
    }
}
