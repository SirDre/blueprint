package main.blueprint;

import main.exceptions.runtime.InvalidBlueprintTemplateException;
import main.space.Space;

/**
 * Blueprint -
 * Defines a building in the game Blueprints.
 * A blueprint defines a 3x2 grid that describes where dice should be positioned
 * and the target heights for each position. each space on the blueprint can
 * either
 * have a target height (1, 2, or 3) indicating a legal placement space and
 * desired
 * stack height or be marked with a prohibited (X) where dice cannot be placed.
 * The blueprints for building construction within the game should be scored as
 * a 6-point bonus
 * if the building perfectly matches the blueprint. When represented as a
 * string, each row of
 * this blueprint is separated by a newline character;
 * e.g., "`1X\n21\n3X`" means "height 1 in row 1 column 1, height 2 in row 2
 * column 1, and <...>".
 * height 3 in row 3 column 1, height 1 in row 2 column 2, and no spaces in row
 * 1 column 2 plus
 * row 3 column 2.
 */
public class Blueprint {

    /**
     * The string representation of the blueprint layout. This is a read-only field
     * that stores the original blueprint format.
     */
    private final String BLUEPRINT;

    /**
     * Blueprint() - Default constructor of blueprint. This constructor should
     * generally not be used directly.
     */
    public Blueprint() {
        this.BLUEPRINT = "";
    }

    /**
     * Constructs a blueprint based on the provided string representation.
     * 
     * @param blueprint The string representation of the blueprint layout, typically
     *                  loaded from a file.
     */
    public Blueprint(String blueprint) {
        // Store the original blueprint
        this.BLUEPRINT = blueprint;
        
        // Skip validation if blueprint is empty
        if (blueprint == null || blueprint.isEmpty()) {
            throw new InvalidBlueprintTemplateException("Invalid blueprint template used.");
        }
        
        // Split the blueprint into rows
        String[] rows;
        if (blueprint.contains("\n")) {
            rows = blueprint.split("\n");
        } else {
            rows = blueprint.split(" ");
        }
        
        // Validate each character in the blueprint
        for (String row : rows) {
            for (char c : row.toCharArray()) {
                if (c != '1' && c != '2' && c != '3' && c != 'X') {
                    throw new InvalidBlueprintTemplateException("Invalid blueprint template used.");        
                }
            }
        }
    }

    /**
     * Checks if the specified position on the blueprint is an open space where dice
     * can be placed.
     *
     * @param space The Space to check
     * @return true if this position has a valid height target (1, 2, or 3) and is
     *         therefore a legal placement space
     */
    public boolean isOpenSpace(Space space) {
        int row = space.rowVal();
        int column = space.colVal();

        // Check if the requested position is within bounds
        if (row < 1 || row > 3 || column < 1 || column > 2) {
            return false;
        }

        // Split the blueprint into rows (could be separated by spaces or newlines)
        String[] rows;
        if (BLUEPRINT.contains("\n")) {
            rows = BLUEPRINT.split("\n");
        } else {
            rows = BLUEPRINT.split(" ");
        }

        // Check if we have enough rows
        if (rows.length < row) {
            return false;
        }

        // Get the characters for the specified row
        String currentRow = rows[row - 1];

        // Check if the column index is within bounds for this row
        if (column > currentRow.length()) {
            return false;
        }

        // Get the character at the specified position
        char spaceChar = currentRow.charAt(column - 1);

        // A space is open if it has a valid height target (1, 2, or 3)
        return spaceChar >= '1' && spaceChar <= '3';
    }

    /**
     * isProhibitedSpace(Space) -
     * Checks if the specified position on the blueprint is a prohibited space
     * where dice cannot be placed (marked with 'X')
     *
     * @param space The Space to check
     * @return true if this position is marked as prohibited (X)
     */
    public boolean isProhibitedSpace(Space space) {
        int row = space.rowVal();
        int column = space.colVal();

        // Check if the requested position is within bounds
        if (row < 1 || row > 3 || column < 1 || column > 2) {
            return false;
        }

        // Split the blueprint into rows (could be separated by spaces or newlines)
        String[] rows;
        if (BLUEPRINT.contains("\n")) {
            rows = BLUEPRINT.split("\n");
        } else {
            rows = BLUEPRINT.split(" ");
        }

        // Check if we have enough rows
        if (rows.length < row) {
            return false;
        }

        // Get the characters for the specified row
        String currentRow = rows[row - 1];

        // Check if the column index is within bounds for this row
        if (column > currentRow.length()) {
            return false;
        }

        // Get the character at the specified position
        char spaceChar = currentRow.charAt(column - 1);

        // A space is prohibited if it is marked with 'X'
        return spaceChar == 'X';
    }

    /**
     * Returns the target height at the specified position on the blueprint.
     * 
     * @param space The Space to check
     * @return The target height (1, 2, or 3) at the given position, or 0 if the
     *         position is prohibited or not a valid height target
     */
    public int heightTargetAt(Space space) {
        int row = space.rowVal();
        int column = space.colVal();

        // Check if the requested position is within bounds
        if (row < 1 || row > 3 || column < 1 || column > 2) {
            return 0;
        }

        // Split the blueprint into rows (could be separated by spaces or newlines)
        String[] rows;
        if (BLUEPRINT.contains("\n")) {
            rows = BLUEPRINT.split("\n");
        } else {
            rows = BLUEPRINT.split(" ");
        }

        // Check if we have enough rows
        if (rows.length < row) {
            return 0;
        }

        // Get the characters for the specified row
        String currentRow = rows[row - 1];

        // Check if the column index is within bounds for this row
        if (column > currentRow.length()) {
            return 0;
        }

        // Get the character at the specified position
        char value = currentRow.charAt(column - 1);

        // Check if it's a valid height target (1, 2, or 3)
        if (value >= '1' && value <= '3') {
            return Character.getNumericValue(value);
        }

        return 0; // Not a height target (might be 'X' or another character)
    }

    /**
     * getHeight(Space) - 
     * Returns the target height at the specified position on
     * the blueprint. This is an alias for heightTargetAt to maintain compatibility
     * with the Building class.
     * 
     * @param space The Space to check
     * @return The target height (1, 2, or 3) at the given position, or -1 if the
     *         position is a prohibited space, or 0 if out of bounds
     */
    public int getHeight(Space space) {
        // Check if this is a prohibited space
        if (isProhibitedSpace(space)) {
            return -1; // Indicates a prohibited space
        }

        // return the height target or 0
        return heightTargetAt(space);
    }

    /**
     * toString() -
     * Returns the string representation of this blueprint. The format consists of
     * the 3 rows separated by newline characters.
     * 
     * @return The string representation of this blueprint
     */
    @Override
    public String toString() {
        if (BLUEPRINT.isEmpty()) {
            return "";
        }

        // If the blueprint already contains newlines, return it as is
        if (BLUEPRINT.contains("\n")) {
            return BLUEPRINT;
        }

        // If the blueprint uses spaces as separators, replace them with newlines
        String[] rows = BLUEPRINT.split(" ");
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < rows.length; i++) {
            result.append(rows[i]);
            if (i < rows.length - 1) {
                result.append("\n");
            }
        }

        return result.toString();
    }
}