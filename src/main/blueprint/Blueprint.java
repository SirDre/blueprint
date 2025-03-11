package main.blueprint;

import java.util.ArrayList;

/**
 * Represents a blueprint in the Blueprints board game.
 * A blueprint is a 3x3 grid that shows where dice can be placed and
 * what heights should be targeted at each position.
 */
public class Blueprint {

    /**
     * The string representation of the blueprint layout.
     * This is a read-only field that stores the original blueprint format.
     */
    private final String BLUEPRINT;

    /**
     * Constructs an empty blueprint.
     * This constructor should generally not be used directly.
     */
    public Blueprint() { 
        this.BLUEPRINT = "";
    }

    /**
     * Constructs a blueprint based on the provided string representation.
     * 
     * @param blueprint The string representation of the blueprint layout,
     *                  typically loaded from a file.
     */
    public Blueprint(String blueprint) {        
        this.BLUEPRINT = blueprint;
    }

    /**
     * Checks if the specified position on the blueprint is an open space
     * where dice can be placed.
     *
     * @param row The row index of the position to check (0-2)
     * @param column The column index of the position to check (0-2)
     * @return true if this position has a valid height target (1, 2, or 3)
     *         and is therefore a legal placement space
     */
    public boolean isOpenSpace(int row, int column) {
        // Check if the requested position is within bounds
        if (row < 0 || column < 0) {
            return false;
        }
        
        String[] rows = BLUEPRINT.split("\n");
        if (rows.length <= row) {
            return false;
        }
        
        String currentRow = rows[row];
        if (currentRow.length() <= column) {
            return false;
        }
        
        char space = currentRow.charAt(column);
        return space >= '1' && space <= '3';
    }

    /**
     * Checks if the specified position on the blueprint is a prohibited space
     * where dice cannot be placed (marked with 'X').
     *
     * @param row The row index of the position to check (0-2)
     * @param column The column index of the position to check (0-2)
     * @return true if this position is marked as prohibited (X)
     */
    public boolean isProhibitedSpace(int row, int column) {
        // Check if the requested position is within bounds
        if (row < 0 || column < 0) {
            return false;
        }
        
        String[] rows = BLUEPRINT.split("\n");
        if (rows.length <= row) {
            return false;
        }
        
        String currentRow = rows[row];
        if (currentRow.length() <= column) {
            return false;
        }
        
        return currentRow.charAt(column) == 'X';
    }

    /**
     * Returns the target height at the specified position on the blueprint.
     * 
     * @param row The row index of the position (0-2)
     * @param column The column index of the position (0-2)
     * @return The target height (1, 2, or 3) at the given position, or 0 if 
     *         the position is out of bounds or not a valid height target
     */
    public int heightTargetAt(int row, int column) {
        // Check if the requested position is within bounds
        if (row < 0 || column < 0) {
            return 0;
        }
        
        String[] rows = BLUEPRINT.split("\n");
        if (rows.length <= row) {
            return 0;
        }
        
        String currentRow = rows[row];
        if (currentRow.length() <= column) {
            return 0;
        }
        
        char value = currentRow.charAt(column);
        if (value >= '1' && value <= '3') {
            return Character.getNumericValue(value);
        }
        
        return 0; // Not a height target
    }
    
    /**
     * Returns the target height at the specified position on the blueprint.
     * This is an alias for heightTargetAt to maintain compatibility with the Building class.
     * 
     * @param row The row index of the position (0-2)
     * @param column The column index of the position (0-2)
     * @return The target height (1, 2, or 3) at the given position, or -1 if 
     *         the position is a prohibited space, or 0 if out of bounds
     */
    public int getHeight(int row, int column) {
        // Check if this is a prohibited space
        if (isProhibitedSpace(row, column)) {
            return -1; // Indicates a prohibited space
        }
        
        // Otherwise return the height target or 0
        return heightTargetAt(row, column);
    }

    /**
     * Returns the string representation of this blueprint.
     * The format consists of the 3 rows separated by newline characters,
     * matching the original input format.
     * 
     * @return The string representation of this blueprint
     */    
    @Override
    public String toString() {
        return BLUEPRINT;
    }
}