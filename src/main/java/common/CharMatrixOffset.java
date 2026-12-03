package common;

public record CharMatrixOffset(int colDelta, int rowDelta) implements Comparable<CharMatrixOffset> {

    public int getRowDelta() {
        return rowDelta;
    }

    public int getColDelta() {
        return colDelta;
    }

    public boolean isSizeZero() {
        return (colDelta == 0 && rowDelta == 0);
    }

    /**
     * Get a new CharMatrixOffset with the offsets added.
     *
     * @param colAdd Column delta to add
     * @param rowAdd Row delta to add
     * @return CharMatrixOffset
     */
    public CharMatrixOffset getAdded(int colAdd, int rowAdd) {
        return new CharMatrixOffset(colDelta + colAdd, rowDelta + rowAdd);
    }

    /**
     * Get a new CharMatrixOffset with the offsets subtracted.
     *
     * @param colSubtract Column delta to subtract
     * @param rowSubtract Row delta to subtract
     * @return CharMatrixOffset
     */
    public CharMatrixOffset getSubtracted(int colSubtract, int rowSubtract) {
        return new CharMatrixOffset(colDelta - colSubtract, rowDelta - rowSubtract);
    }

    /**
     * Get a new CharMatrixOffset with the offsets inverted.
     *
     * @return CharMatrixOffset
     */
    public CharMatrixOffset getInverse() {
        return new CharMatrixOffset(colDelta * -1, rowDelta * -1);
    }

    /**
     * Get the size of the offset, defined as the sum of the absolute values of the
     * column and row deltas.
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

    @Override
    public CharMatrixOffset clone() {
        return new CharMatrixOffset(colDelta, rowDelta);
    }

    /**
     * Orders by column delta first, then by row delta.
     */
    @Override
    public int compareTo(CharMatrixOffset o) {
        return colDelta == o.getColDelta() ? Integer.compare(rowDelta, o.getRowDelta())
                : Integer.compare(colDelta, o.getColDelta());
    }
}
