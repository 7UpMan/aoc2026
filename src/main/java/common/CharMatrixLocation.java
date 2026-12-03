package common;

public record CharMatrixLocation(int col, int row) implements Comparable<CharMatrixLocation> {

    public CharMatrixLocation(CharMatrixLocation location) {
        this(location.getCol(), location.getRow());
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public String toString() {
        return String.format("[X: %d, Y: %d]", col, row);
    }

    public boolean isEqual(CharMatrixLocation otherLocation) {
        return col == otherLocation.getCol() && row == otherLocation.getRow();
    }

    /**
     * Returns a new CharMatrixLocation object that is the current Location with the
     * CharMatrixOffset added.
     *
     * @param offset Offset to add
     * @return CharMatrixLocation
     */
    public CharMatrixLocation addOffset(CharMatrixOffset offset) {
        return new CharMatrixLocation(col + offset.getColDelta(), row + offset.getRowDelta());
    }

    /**
     * Returns a new CharMatrixLocation object that is the current Location with the
     * CharMatrixOffset subtracted.
     *
     * @param offset Offset to subtract
     * @return CharMatrixLocation
     */
    public CharMatrixLocation subtractOffset(CharMatrixOffset offset) {
        return new CharMatrixLocation(col - offset.getColDelta(), row - offset.getRowDelta());
    }

    /**
     * Orders by column first, then by row.
     */
    @Override
    public int compareTo(CharMatrixLocation o) {
        return col == o.getCol() ? Integer.compare(row, o.getRow()) : Integer.compare(col, o.getCol());
    }

    /**
     * Returns a new CharMatrixLocation object that is the current Location with the
     * provided deltas added.
     *
     * @param colDelta Column delta to add
     * @param rowDelta Row delta to add
     * @return CharMatrixLocation
     */
    public CharMatrixLocation addOffset(int colDelta, int rowDelta) {
        return new CharMatrixLocation(col + colDelta, row + rowDelta);
    }

    /**
     * Provides a CharMatrixOffset object which has the details from the current
     * location to the provided location.
     *
     * @param otherLocation Target location
     * @return CharMatrixOffset
     */
    public CharMatrixOffset deltaToLocation(CharMatrixLocation otherLocation) {
        return new CharMatrixOffset(
                otherLocation.getCol() - getCol(),
                otherLocation.getRow() - getRow());
    }

    @Override
    public CharMatrixLocation clone() {
        return new CharMatrixLocation(col, row);
    }
}
