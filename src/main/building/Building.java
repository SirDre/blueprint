package main.building;

import java.util.ArrayList;

import main.blueprint.Blueprint;
import main.exceptions.checked.InvalidBuildingException;
import main.exceptions.runtime.InvalidLevelException;
import main.scorers.GlassScorer;
import main.scorers.RecycledScorer;
import main.scorers.StoneScorer;
import main.scorers.WoodScorer;
import main.violations.RuleViolation;
import main.violations.ViolationList;
import main.space.Col;
import main.space.Row;
import main.space.Space;

/**
 * Building Class -
 * Building Represents a building in the game. A building is
 * made up of 3 rows and 2 columns of DiceStacks. The building can be checked
 * for validity and rule violations.
 */
public class Building {

    // constants for building dimensions
    public static final int MAX_ROWS = 3;
    public static final int MAX_COLS = 2;
    public static final int MAX_DICE = 6;

    private DiceStack[][] building; // field to hold the six (3 rows, 2 cols) DiceStacks that make up this Building.
    private int height; // field to hold the height of this Building.
    private boolean isValid; // field to hold whether this Building is valid.
    private int numberOfDice; // field to hold the number of dice currently in this Building.
    private int maxStack; // the height of the tallest stack in the building.
    private ViolationList buildingRuleViolations; // field to hold the rule violations of this Building.

    /**
     * Constructs an empty building.
     *
     * initializes the 3x2 grid of DiceStacks and sets initial values.
     */
    public Building() {
        building = new DiceStack[MAX_ROWS][MAX_COLS];
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLS; col++) {

                building[row][col] = new DiceStack();
            }
        }
        height = this.getHeight();
        numberOfDice = this.getNumDice();
        isValid = this.isValid();
        maxStack = this.getHeight();
        buildingRuleViolations = new ViolationList();
    }

    /**
     * Building Constructor(Building) - Copy constructor because the DiceStack[][]
     * and ViolationList fields can be modified, you need to make sure that NEW
     * fields are constructed for the copy.
     * 
     * @param buildings the building to copy
     */
    public Building(Building buildings) {
        // Initialize the 2D array of DiceStacks
        building = new DiceStack[MAX_ROWS][MAX_COLS];

        // Create new, empty DiceStacks
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLS; col++) {
                building[row][col] = new DiceStack();
            }
        }

        // Copy each die manually to ensure deep copying
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLS; col++) {
                // Get the height of this stack in the source building
                int stackHeight = buildings.getHeight(row, col);

                // Copy each die in the stack
                for (int level = 0; level < stackHeight; level++) {
                    // Get the die from the source building
                    // Convert from 0-based internal to 1-based external indices for Space
                    Space space = Space.from(Row.at(row + 1), Col.at(col + 1));
                    // Also convert level from 0-based to 1-based for getDie
                    Die die = buildings.getDie(space, level + 1);

                    // Create a deep copy of the die and add it to the stack
                    if (die != null) {
                        building[row][col].add(new Die(die));
                    }
                }
            }
        }

        // Copy primitive fields
        height = buildings.getHeight();
        isValid = buildings.isValid();
        numberOfDice = buildings.getNumDice();
        maxStack = buildings.getHeight(); // Copy the height of the tallest stack

        // Create a new ViolationList (deep copy)
        buildingRuleViolations = new ViolationList(buildings.buildingRuleViolations);
    }

    /**
     * add a die to the stack at the specified position in the building. Updates
     * building properties like height and number of dice.
     * 
     * @param die   the die to add
     * @param space the space position where to add the die
     * @throws InvalidBuildingException if adding the die would create rule
     *                                  violations
     */
    public void add(Die die, Space space) throws InvalidBuildingException {
        // First check if the die is null
        if (die == null) {
            throw new IllegalArgumentException("<< DIE CANNOT BE NULL >>");
        }

        // Extract row and column from Space
        int row = space.rowVal();
        int column = space.colVal();

        // Convert to 0-based indices for internal use
        int adjustedRow = row - 1;
        int adjustedColumn = column - 1;

        // Validate indices
        if (adjustedRow < 0 || adjustedRow >= MAX_ROWS || adjustedColumn < 0 || adjustedColumn >= MAX_COLS) {
            return; // Invalid position
        }

        // Add die to the stack (always add it, even if there are violations)
        building[adjustedRow][adjustedColumn].add(die);

        // Update number of dice
        numberOfDice++;

        // Check for rule violations
        ViolationList violations = getViolations();

        // Throw an exception if there are violations, but don't remove the die
        if (violations.hasViolations()) {
            throw new InvalidBuildingException("Building has these violations: " + violations.toString() + ".");
        }
    }

    /**
     * add(DiceStack, Space) -
     * add a dice stack to a set position in the building. update building
     * properties eg position.
     * 
     * @param diceStack the stack of dice to add
     * @param space     the space position where to add the dice stack (1-based
     *                  indices)
     * @throws InvalidBuildingException if adding the dice stack would create rule
     *                                  violations
     */
    public void add(DiceStack diceStack, Space space) throws InvalidBuildingException {
        // First check if the dice stack is null
        if (diceStack == null) {
            throw new IllegalArgumentException("<< DICE STACK CANNOT BE NULL >>");
        }
        // Check if the dice stack is empty
        if (diceStack.isEmpty()) {
            return; // Nothing to add
        }

        // Extract row and column from Space
        int row = space.rowVal() - 1; // Convert to 0-based index
        int column = space.colVal() - 1; // Convert to 0-based index

        // Validate indices
        if (row < 0 || row >= MAX_ROWS || column < 0 || column >= MAX_COLS) {
            return; // Invalid position
        }

        // Get all dice from the new stack
        ArrayList<Die> diceToAdd = diceStack.getDice();

        // Add each die individually to the building's stack
        for (Die die : diceToAdd) {
            building[row][column].add(die);
            numberOfDice++;
        }

        // Check for rule violations
        ViolationList violations = getViolations();

        // Throw an exception if there are violations, but don't remove the dice
        if (violations.hasViolations()) {
            throw new InvalidBuildingException("Building has these violations: " + violations.toString() + ".");
        }
    }

    /*
     * check if the building is empty (contains no dice).
     * 
     * @return true if the building is empty, false otherwise
     */
    public boolean isEmpty() {
        return numberOfDice == 0;
    }

    /*
     * isValid() check if the building is valid according to the game rules.
     * 
     * @return true if the building is valid, false otherwise
     */
    public boolean isValid() {
        // Get the current violations - this will update the internal violations list
        ViolationList violations = getViolations();

        // Return true if there are no violations, false otherwise
        return !violations.hasViolations();
    }

    /**
     * getDie(Space, int) - get a die from the building at set position.
     * 
     * @param space the space position of the die
     * @param level the height level of the die in the stack (1-based)
     * @return the die at the set position, or null if not found
     */
    public Die getDie(Space space, int level) throws InvalidLevelException {
        // First, check if level is valid (must be at least 1)
        if (level <= 0) {
            throw new InvalidLevelException(String.format("No die at level %d at [%d,%d].",
                    level, space.rowVal(), space.colVal()));
        }

        // Extract row and column from Space
        int row = space.rowVal();
        int column = space.colVal();

        // Convert to 0-based indices for internal use
        int adjustedRow = row - 1;
        int adjustedColumn = column - 1;
        // int adjustedLevel = level; // - 1; // Convert to 0-based index

        // Validate indices
        if (adjustedRow < 0 || adjustedRow >= MAX_ROWS || adjustedColumn < 0 || adjustedColumn >= MAX_COLS) {
            return null; // Invalid position
        }

        DiceStack stack = building[adjustedRow][adjustedColumn]; // get the stack at the position

        // Check if the requested level exceeds stack height
        if (level > stack.getHeight()) {
            throw new InvalidLevelException(String.format("No die at level %d at [%d,%d].",
                    level, row, column));
        }

        return stack.getDie(level);
    }

    /**
     * getStack(Space)
     * get the dice stack at the specified position.
     * 
     * @param space the space position to get the stack from
     * @return the dice stack at the position, or null if position is invalid
     */
    public DiceStack getStack(Space space) {
        // Extract row and column from Space
        int row = space.rowVal() - 1; // Convert to 0-based index
        int column = space.colVal() - 1; // Convert to 0-based index

        if (row < 0 || row >= MAX_ROWS || column < 0 || column >= MAX_COLS) {
            return null;
        }

        return new DiceStack(building[row][column]); // return a copy of the stack
    }

    /**
     * get the total value of dice in the building.
     * 
     * @return the number of dice
     */
    public int getNumDice() {
        return numberOfDice;
    }

    /**
     * getHeight() - get the height of the tallest stack in the building.
     * 
     * @return the height of the building (the tallest stack)
     */
    public int getHeight() {
        // Find the maximum height among all stacks
        int maxHeight = 0;
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLS; col++) {
                int stackHeight = building[row][col].getHeight();
                if (stackHeight > maxHeight) {
                    maxHeight = stackHeight;
                }
            }
        }
        return maxHeight;
    }

    /**
     * getHeight(int, int) - Get the height of a specific stack in the building.
     * 
     * @param row    The row position (0-based index)
     * @param column The column position (0-based index)
     * @return The height of the stack at the specified position
     */
    public int getHeight(int row, int column) {
        if (row < 0 || row >= MAX_ROWS || column < 0 || column >= MAX_COLS) {
            return 0; // Invalid position
        }
        return building[row][column].getHeight();
    }

    /**
     * getViolations Check for rule violations in the building. This includes
     * checking for descending dice, overlarge building, and overlarge stacks.
     * 
     * @return A ViolationList containing any violations found
     */
    public ViolationList getViolations() {
        ViolationList violations = new ViolationList();

        // Count the total number of dice in the building
        int totalDiceCount = 0;
        int maxStackHeight = 0;

        // Check each stack for violations
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLS; col++) {
                DiceStack stack = building[row][col]; // Get the current stack
                int stackHeight = stack.getHeight();

                // Keep track of the largest stack
                if (stackHeight > maxStackHeight) {
                    maxStackHeight = stackHeight;
                }

                // Add to total dice count
                totalDiceCount += stackHeight;

                // Check for overlarge stacks (more than MAX_DICE dice in a single stack)
                if (stackHeight > MAX_DICE) {
                    violations.add(RuleViolation.STACK_OVERLARGE); // overlarge stack violation
                } else if (stackHeight > 0) {
                    // Check for descending dice violation
                    // Manually check if the stack has descending dice (since DiceStack doesn't have
                    // hasDescendingDice())
                    boolean hasDescendingDice = false;
                    for (int i = 1; i < stackHeight; i++) {
                        // Compare current die with the one below it
                        Die upperDie = stack.getDie(i + 1);
                        Die lowerDie = stack.getDie(i);
                        // If the upper die has a lower face value than the lower die
                        if (upperDie.getFace() < lowerDie.getFace()) {
                            hasDescendingDice = true;
                            break;
                        }
                    }

                    if (hasDescendingDice) {
                        violations.add(RuleViolation.DESCENDING_DICE); // descending dice violation
                    }

                    boolean hasOverlargeDice = false; // reset for next stack
                    // check for overlarge dice (more than MAX_DICE dice in a single stack)
                    for (int i = 0; i < stackHeight; i++) {
                        Die die = stack.getDie(i + 1); // get the die at the current level
                        if (die.getFace() > MAX_DICE) {
                            hasOverlargeDice = true;
                            break;
                        }
                    }
                    if (hasOverlargeDice) {
                        violations.add(RuleViolation.BUILDING_OVERLARGE); // overlarge building violation); // overlarge
                                                                          // stack violation
                    }

                    // check for building overlarge

                }

                // Add any violations that may exist in the individual stacks
                violations.addAll(stack.getViolations());
            }
        }

        // Update the number of dice
        numberOfDice = totalDiceCount;

        // Check for building overlarge (more than MAX_DICE dice)
        if (totalDiceCount > MAX_DICE) {
            violations.add(RuleViolation.BUILDING_OVERLARGE); // overlarge building violation
        }

        // Update the building height
        height = maxStackHeight;

        // Store the violations in the building
        buildingRuleViolations = new ViolationList(violations);

        // Update the validity flag based on violations
        isValid = !violations.hasViolations();

        return new ViolationList(violations);
    }

    /**
     * get a new GlassScorer for scoring glass dice.
     * 
     * @return a glass scorer for this building
     */
    public GlassScorer getGlassScorer() {
        return new GlassScorer(this);
    }

    /**
     * Get a new RecycledScorer for scoring recycled dice.
     * 
     * @return a recycled scorer for this building
     */
    public RecycledScorer getRecycledScorer() {
        return new RecycledScorer(this);
    }

    /**
     * Get a new StoneScorer for scoring stone dice
     * 
     * @return a stone scorer for this building
     */
    public StoneScorer getStoneScorer() {
        return new StoneScorer(this);
    }

    /**
     * Gets a new WoodScorer for scoring wood dice
     * 
     * @return a wood scorer for this building
     */
    public WoodScorer getWoodScorer() {
        return new WoodScorer(this);
    }

    /**
     * Gets a list of all dice in the building.
     * 
     * @param material the material type to filter by
     * 
     * @return an ArrayList containing all dice of the specified material
     */
    public ArrayList<Die> all(Material material) {
        ArrayList<Die> dice = new ArrayList<>();

        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLS; col++) {

                DiceStack stack = building[row][col]; // current stack

                for (int index = 0; index < stack.getHeight(); index++) {
                    Die die = stack.getDie((index + 1)); // get the die at the current level
                    if (die.getMaterial() == material) { // check if the die is of the specified material
                        dice.add(die); // add the die to the list
                    }
                }
            }
        }

        return dice; // return the list of dice
    }

    /**
     * Get a list of all dice at a specific level
     * 
     * @param material the material type to filter by
     * @param level    the level to retrieve dice from (0-based)
     * @return an ArrayList containing all dice of the specified material at the
     *         specified level
     */
    public ArrayList<Die> allOnLevel(Material material, int level) {
        // Create a new ArrayList to hold the dice matching the criteria
        ArrayList<Die> dice = new ArrayList<>();

        // Check if level is valid
        if (level <= 0) {
            throw new InvalidLevelException(String.format("Building has no die at level %d.", level));
        }

        // Convert the externally provided 1-based level to our internal 0-based
        // indexing
        // int adjustedLevel = level - 1;

        // Get the current height of the tallest stack in the building
        int currentHeight = getHeight();

        // Check if the requested level exceeds the building's height
        if (level > currentHeight) {
            throw new InvalidLevelException(String.format("Building has no die at level %d.", level));
        }

        // Iterate through each position in the building grid
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLS; col++) {

                DiceStack stack = building[row][col]; // Get the DiceStack position

                // Check if the adjusted level is within the height of this specific stack
                if (level < stack.getHeight()) {
                    // Get the die at the specified level in this stack
                    Die die = stack.getDie(level);

                    // Check if the die's material matches
                    if (die.getMaterial() == material) {
                        // If it matches, add it to the list
                        dice.add(die);
                    }
                }
            }
        }

        // Return the list of matching dice
        return dice;
    }

    /**
     * allAdjacentTo(Material) -
     * Get a list of all dice adjacent to any die of the specified material. Dice
     * are adjacent if they share a face with another die.
     * 
     * @param material The material type to find adjacent dice for
     * @return A list of all dice adjacent to dice of the provided material in this
     *         building
     */
    public ArrayList<Die> allAdjacentTo(Material material) {
        ArrayList<Die> adjacentDice = new ArrayList<>();

        // for each die of the specified material, find its adjacent dice
        for (int row = 0; row < MAX_ROWS; row++) {
            for (int col = 0; col < MAX_COLS; col++) {
                DiceStack stack = building[row][col]; // current stack

                for (int level = 0; level < stack.getHeight(); level++) {
                    Die currentDie = stack.getDie(level);

                    // if this die is of the material we're looking for
                    if (currentDie.getMaterial() == material) {
                        // Check die above (if not at top of stack)
                        if (level + 1 < stack.getHeight()) {
                            Die aboveDie = stack.getDie(level + 1); // get the die above
                            if (!adjacentDice.contains(aboveDie)) {
                                adjacentDice.add(aboveDie); // add the die to the list
                            }
                        }

                        // Check die below (if not at bottom of stack)
                        if (level > 0) {
                            Die belowDie = stack.getDie(level - 1);
                            if (!adjacentDice.contains(belowDie)) {
                                adjacentDice.add(belowDie);
                            }
                        }

                        // Check adjacent positions (north, south, east, west)
                        // Keep in mind we're working with 0-based indices internally

                        // North (row - 1, col)
                        if (row > 0 && level < building[row - 1][col].getHeight()) {
                            Die northDie = building[row - 1][col].getDie(level);
                            if (!adjacentDice.contains(northDie)) {
                                adjacentDice.add(northDie);
                            }
                        }

                        // South (row + 1, col)
                        if (row + 1 < MAX_ROWS && level < building[row + 1][col].getHeight()) {
                            Die southDie = building[row + 1][col].getDie(level);
                            if (!adjacentDice.contains(southDie)) {
                                adjacentDice.add(southDie);
                            }
                        }

                        // West (row, col - 1)
                        if (col > 0 && level < building[row][col - 1].getHeight()) {
                            Die westDie = building[row][col - 1].getDie(level);
                            if (!adjacentDice.contains(westDie)) {
                                adjacentDice.add(westDie);
                            }
                        }

                        // East (row, col + 1)
                        if (col + 1 < MAX_COLS && level < building[row][col + 1].getHeight()) {
                            Die eastDie = building[row][col + 1].getDie(level);
                            if (!adjacentDice.contains(eastDie)) {
                                adjacentDice.add(eastDie);
                            }
                        }
                    }
                }
            }
        }

        return adjacentDice;
    }

    /**
     * getMaterial Die reference - Mostly because most of the methods in the
     * building class are about getting information about the dice in the building.
     * This method is used to get the material of a die at a specific position. This
     * is useful for scoring the building.
     * 
     * @param row    The row position (1-3)
     * @param column The column position (1-2)
     * @param level  The height level of the die in the stack (1-based)
     * @return The material of the die, or null if no die at the position
     */
    public Material getMaterial(int row, int column, int level) {
        // Create a space for the die (Space expects 1-based indices)
        Space space = Space.from(Row.at(row), Col.at(column));

        // Get the die (level is already 1-based)
        Die die = getDie(space, level);

        // Return the material or null
        if (die != null) {
            return die.getMaterial();
        } else {
            return null;
        }
    }

    /**
     * getPositionDice Die reference - Mostly because most of the methods in the
     * building class are about getting information about the dice in the building.
     * This method is used to get the face value of a die at a specific position.
     * This is useful for scoring the building.
     * 
     * @param row    The row position (0-2)
     * @param column The column position (0-1)
     * @return The number of dice at that position
     */
    public int getPositionDice(int row, int column) {
        if (row < 0 || row >= MAX_ROWS || column < 0 || column >= MAX_COLS) {
            return 0; // invalid position
        }
        return building[row][column].getHeight();
    }

    /**
     * getFace -
     * Mostly because most of the methods in the
     * building class are about getting information about the dice in the building.
     * This method is used get the face value of a die at the specified position.
     * This is useful for scoring the building.
     * 
     * @param row    The row position (1-3)
     * @param column The column position (1-2)
     * @param level  The height level of the die in the stack (1-based)
     * @return The face value of the die, or 0 if no die at the position
     */
    public int getFace(int row, int column, int level) {
        // Create a space for the die (Space expects 1-based indices)
        Space space = Space.from(Row.at(row), Col.at(column));

        // Get the die (level is already 1-based)
        Die die = getDie(space, level);

        // Return the face value or 0
        if (die != null) {
            return die.getFace();
        } else {
            return 0;
        }
    }

    /**
     * getBlueprint(Blueprint) - Check if the building matches the provided
     * blueprint.
     * 
     * @param blueprint The blueprint to check against
     * @return true if the building matches the blueprint, false otherwise
     */
    public boolean getBlueprint(Blueprint blueprint) {
        // First check if the building has any rule violations
        if (buildingRuleViolations.hasViolations()) {
            return false;
        }

        // Check each position in the blueprint
        for (int row = 1; row <= MAX_ROWS; row++) {
            for (int col = 1; col <= MAX_COLS; col++) {

                // Create a space for the die
                Space space = Space.from(Row.at(row), Col.at(col));

                // Get the expected height from the blueprint (1-based indices)
                int expectedHeight = blueprint.getHeight(space);

                // Get the actual stack height (0-based indices, need to convert)
                int actualHeight = getHeight(row - 1, col - 1);

                // If this is a prohibited space (marked with X in the blueprint)
                if (expectedHeight == -1) {
                    // There should be no dice here
                    if (actualHeight > 0) {
                        return false;
                    }
                }
                // If there's a target height (1-3), the stack must match it exactly
                else if (expectedHeight > 0) {
                    if (actualHeight != expectedHeight) {
                        return false;
                    }
                }
                // If the blueprint has a 0 (out of bounds or not specified), any height is fine
            }
        }

        // If we got here, the building matches the blueprint
        return true;
    }

    /**
     * toString() - Returns the string representation of this Building. The format
     * consists of the 3 rows separated by newline characters, matching the original
     * input format.
     * 
     * @return The string representation of this blueprint
     */
    @Override
    public String toString() {
        if (isEmpty()) {
            return "<< EMPTY BUILDING >>";
        }

        String result = "";

        // Row 2 (top section - 3 lines)
        result += appendLines(0) + "\n";

        // Section divider
        result += "==+==\n";

        // Row 1 (middle section - 3 lines)
        result += appendLines(1) + "\n";

        // Section divider
        result += "==+==\n";

        // Row 0 (bottom section - 3 lines)
        result += appendLines(2) + "\n";

        // Remove trailing newline if exists
        if (result.length() > 0 && result.charAt(result.length() - 1) == '\n') {
            result = result.substring(0, result.length() - 1); // remove the last newline
        }

        return result;
    }

    /**
     * appendLines(int) - The building is represented as three
     * sections, each consisting of three/four lines. Each section represents a row
     * of the building, with two columns for the left and right stacks.
     *
     * Returns a string representation of the building, formatted as in the original
     * file.
     * 
     * @param row The row to append
     */
    private String appendLines(int row) {
        // Get dice stacks for this row
        DiceStack leftStack = building[row][0];
        DiceStack rightStack = building[row][1];

        // Get dice from each stack
        ArrayList<Die> leftDice = leftStack.getDice();
        ArrayList<Die> rightDice = rightStack.getDice();

        maxStack = getHeight(); // get the height of the tallest stack

        String result = "";
        // Initialize the maxStack variable
        // for (int i = maxStack; i >= 0; i--) {
        for (int i = maxStack - 1; i >= 0; i--) {
            String leftCell = "--";
            String rightCell = "--";

            // Calculate the index in the dice list
            // We need to access dice from bottom to top
            int leftIndex = i;
            int rightIndex = i;

            // If there's a die at this position, get its string representation
            if (leftIndex >= 0 && leftIndex < leftDice.size()) {
                leftCell = leftDice.get(leftIndex).toString();
            }

            if (rightIndex >= 0 && rightIndex < rightDice.size()) {
                rightCell = rightDice.get(rightIndex).toString();
            }

            // Concatenate the formatted line
            result += leftCell + "|" + rightCell + "\n";
        }
        return result;
    }

}