package main.space;

/**
 * Represents a space on a Blueprint. Spaces are located at the
 * intersection of a Row and a Col.
 * 
 * Since attempting to create a Row or Col with an invalid value
 * is impossible, a Space is guaranteed to be valid!
 * 
 */
public class Space {
    private final Row row;
    private final Col col;

    private Space(Row row, Col col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Returns a Space located at a given Row and Col.
     * 
     * @param row the Row this Space is on
     * @param col the Col this Space is on
     * @return a Space located at (row,col)
     */
    public static Space from(Row row, Col col) {
        return new Space(row, col);
    }

    /**
     * Space -
     * Returns a Space located at a given Col and Row.
     * 
     * @param col the Col this Space is on
     * @param row the Row this Space is on
     * @return a Space located at (row,col)
     */
    public static Space from(Col col, Row row) {
        return new Space(row, col);
    }

    /**
     * rowVal -
     * Returns the Row of this Space.
     * 
     * @return the Row of this Space
     */
    public int rowVal() {
        return row.getVal();
    }

    /**
     * colVal -
     * Returns the Col of this Space.
     * 
     * @return the Col of this Space
     */
    public int colVal() {
        return col.getVal();
    }
    
    /**
     * Returns a string representation of this Space in the format [row,col].
     * 
     * @return a string representation of this Space
     */
    @Override
    public String toString() {
        return "[" + rowVal() + "," + colVal() + "]";
    }
}