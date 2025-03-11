package main.building;

import java.util.ArrayList;

import main.blueprint.Blueprint;
import main.scorers.GlassScorer;
import main.scorers.RecycledScorer;
import main.scorers.StoneScorer;
import main.scorers.WoodScorer;
import main.violations.RuleViolation;
import main.violations.ViolationList;

/**
 * Represents a building in the Blueprints game.
 * A building consists of a 3x2 grid of DiceStacks.
 */
public class Building {
   
    // Constants for building dimensions
    private static final int ROWS = 3;
    private static final int COLUMNS = 2;
    private static final int MAX_DICE = 6;

    private DiceStack[][] building; // Field to hold the six (3 rows, 2 cols) DiceStacks that make up this Building
    private int height; // Field to hold the height of this Building
    private boolean isValid; // Field to hold whether this Building is valid
    private int numberOfDice; // Field to hold the number of dice currently in this Building
    private ViolationList buildingRuleViolations; // Field to hold the rule violations of this Building

    /**
     * Constructs an empty building.
     * Initializes the 3x2 grid of DiceStacks and sets initial values.
     */
    public Building() {
        building = new DiceStack[ROWS][COLUMNS];
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                building[row][col] = new DiceStack();
            }
        }
        height = 0;
        numberOfDice = 0;
        isValid = true; // An empty building is valid by default
        buildingRuleViolations = new ViolationList();
    }

    /**
     * Building Copy Constructor
     * Creates a deep copy of the provided building.
     * Because the DiceStack[][] and ViolationList fields can be modified, 
     * new fields are constructed for the copy.
     * 
     * @param buildings The building to copy
     */
    public Building(Building buildings) {        
        building = new DiceStack[ROWS][COLUMNS]; // Create new arrays and objects 
        
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {                
                building[row][col] = new DiceStack(buildings.building[row][col]); // Copy of each stack
            }
        }
        
        // Copy primitive fields
        height = buildings.height;
        isValid = buildings.isValid;
        numberOfDice = buildings.numberOfDice;
        
        // Create a new violation list (not just a reference)
        buildingRuleViolations = new ViolationList(buildings.buildingRuleViolations);
    }

    /**
     * Add a die to the stack at the specified position in the building.
     * Updates building properties like height and number of dice.
     * 
     * @param die The die to add
     * @param row The row position (0-2)
     * @param column The column position (0-1)
     */
    public void add(Die die, int row, int column) {
        // Validate indices
        if (row < 0 || row >= ROWS || column < 0 || column >= COLUMNS) {
            return; // Invalid position
        }
        
        DiceStack stack = building[row][column];  // Current stack
        stack.add(die);
        
        // Update building information
        numberOfDice++;

        // Update height if necessary
        if (stack.getHeight() > height) {
            height = stack.getHeight();
        }
    }

    /**
     * Add a dice stack to a set position in the building.
     * Updates building properties like height and number of dice.
     * 
     * @param diceStack The stack of dice to add
     * @param row The row position (0-2)
     * @param column The column position (0-1)
     */
    public void add(DiceStack diceStack, int row, int column) {
        // Validate indices
        if (row < 0 || row >= ROWS || column < 0 || column >= COLUMNS) {
            return; // Invalid position
        }
        
        // Replace the stack at the position
        building[row][column] = new DiceStack(diceStack);

        // Recalculate total number of dice and height
        recalculateBuildingProperties();
    }

    /**
     * Helper method to recalculate the building's properties
     * (number of dice and height) after modifications.
     */
    private void recalculateBuildingProperties() {
        numberOfDice = 0;
        height = 0;
        
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                numberOfDice += building[row][col].getHeight();
                if (building[row][col].getHeight() > height) {
                    height = building[row][col].getHeight();
                }
            }
        }
    }

    /**
     * Check if the building is empty (contains no dice).
     * 
     * @return true if the building is empty, false otherwise
     */
    public boolean isEmpty() {
        return numberOfDice == 0;
    }

    /**
     * Check if the building is valid according to the game rules.
     * 
     * @return true if the building is valid, false otherwise
     */
    public boolean isValid() {
        return isValid;
    }

    /**
     * Get a die from the building at the specified position.
     * 
     * @param row The row position (0-2)
     * @param column The column position (0-1)
     * @param level The height level of the die in the stack (0-based)
     * @return The die at the specified position, or null if not found
     */
    public Die getDie(int row, int column, int level) {
        // Validate indices
        if (row < 0 || row >= ROWS || column < 0 || column >= COLUMNS || level < 0) {
            return null; // Invalid position
        }

        DiceStack stack = building[row][column]; // Current stack

        if (level >= stack.getHeight()) {
            return null;
        }

        return stack.getDie(level);
    }

    /**
     * Get the material of a die at the specified position.
     * 
     * @param row The row position (0-2)
     * @param column The column position (0-1)
     * @param level The height level of the die in the stack (0-based)
     * @return The material of the die, or null if no die at the position
     */
    public Material getMaterial(int row, int column, int level) {
        Die die = getDie(row, column, level);
        return die != null ? die.getMaterial() : null;
    }

    /**
     * Get the dice stack at the specified position.
     * 
     * @param row The row position (0-2)
     * @param column The column position (0-1)
     * @return The dice stack at the position, or null if position is invalid
     */
    public DiceStack getStack(int row, int column) {
        if (row < 0 || row >= ROWS || column < 0 || column >= COLUMNS) {
            return null;
        }
        
        return new DiceStack(building[row][column]); // Return a copy of the stack
    }

    /**
     * Get the total number of dice in the building.
     * 
     * @return The number of dice
     */
    public int getNumDice() {
        return numberOfDice;
    }

    /**
     * Get the height of the building.
     * 
     * @return The height of the building
     */
    public int getHeight() {
        return height;
    }

    /**
     * Get the height of a specific stack in the building.
     * 
     * @param row The row position (0-2)
     * @param column The column position (0-1)
     * @return The height of the stack at the specified position
     */
    public int getHeight(int row, int column) {
        if (row < 0 || row >= ROWS || column < 0 || column >= COLUMNS) {
            return 0; // Invalid position
        }
        return building[row][column].getHeight();
    }

    /**
     * Get the list of rule violations for the building.
     * 
     * @return The violation list
     */
    public ViolationList getViolations() {
        return new ViolationList(buildingRuleViolations);
    }

    /**
     * Get the number of rows in the building.
     * 
     * @return The number of rows
     */
    public int getRows() {
        return ROWS;
    }

    /**
     * Get the number of columns in the building.
     * 
     * @return The number of columns
     */
    public int getColumns() {
        return COLUMNS;
    }

    /**
     * Get a new GlassScorer for scoring glass dice.
     * 
     * @return A glass scorer for this building
     */
    public GlassScorer getGlassScorer() {
        return new GlassScorer(this);
    }

    /**
     * Get a new RecycledScorer for scoring recycled dice.
     * 
     * @return A recycled scorer for this building
     */
    public RecycledScorer getRecycledScorer() {
        return new RecycledScorer(this);
    }

    /**
     * Get a new StoneScorer for scoring stone dice.
     * 
     * @return A stone scorer for this building
     */
    public StoneScorer getStoneScorer() {
        return new StoneScorer(this);
    }

    /**
     * Get a new WoodScorer for scoring wood dice.
     * 
     * @return A wood scorer for this building
     */
    public WoodScorer getWoodScorer() {
        return new WoodScorer(this);
    }

    /**
     * Get a list of all dice in the building of a specific material.
     * 
     * @param material The material type to filter by
     * @return An ArrayList containing all dice of the specified material
     */
    public ArrayList<Die> all(Material material) {
        ArrayList<Die> dice = new ArrayList<>();
        
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                DiceStack stack = building[row][col]; // Current stack

                for (int level = 0; level < stack.getHeight(); level++) {
                    Die die = stack.getDie(level); // Get the die at the current level
                    if (die.getMaterial() == material) { // Check if the die is of the specified material
                        dice.add(die); // Add the die to the list
                    }
                }
            }
        }
        
        return dice; // Return the list of dice
    }

    /**
     * Get a list of all dice at a specific level of a specific material.
     * 
     * @param material The material type to filter by
     * @param level The level to retrieve dice from (0-based)
     * @return An ArrayList containing all dice of the specified material at the specified level
     */
    public ArrayList<Die> allOnLevel(Material material, int level) {
        ArrayList<Die> dice = new ArrayList<>();
        
        if (level < 0 || level >= height) {
            return dice; // Empty list for invalid level
        }
        
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                DiceStack stack = building[row][col]; // Current stack
                
                if (level < stack.getHeight()) {
                    Die die = stack.getDie(level);
                    if (die.getMaterial() == material) {
                        dice.add(die);
                    }
                }
            }
        }
        
        return dice;
    }

    /**
     * Get a list of all dice adjacent to any die of the specified material.
     * Dice are adjacent if they share a face with another die.
     * 
     * @param material The material type to find adjacent dice for
     * @return A list of all dice adjacent to dice of the provided material in this building
     */
    public ArrayList<Die> allAdjacentTo(Material material) {
        ArrayList<Die> adjacentDice = new ArrayList<>();
        
        // Get all dice of the specified material
        ArrayList<Die> materialDice = all(material);
        
        // For each die of the specified material, find its adjacent dice
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                DiceStack stack = building[row][col];
                
                for (int level = 0; level < stack.getHeight(); level++) {
                    Die currentDie = stack.getDie(level);
                    
                    // If this die is of the material we're looking for
                    if (currentDie.getMaterial() == material) {
                        // Get all adjacent dice and add them to our result list
                        ArrayList<Die> adjacent = getAdjacentDice(row, col, level);
                        
                        for (Die adjacentDie : adjacent) {
                            // Avoid duplicates
                            if (!adjacentDice.contains(adjacentDie)) {
                                adjacentDice.add(adjacentDie);
                            }
                        }
                    }
                }
            }
        }
        
        return adjacentDice;
    }

    /**
     * Check for rule violations in the building.
     * This includes checking for descending dice, overlarge building, and overlarge stacks.
     * Note: INVALID_PLACEMENT is checked separately in matchesBlueprint.
     * 
     * @return A ViolationList containing any violations found
     */
    public ViolationList checkViolations() {
        ViolationList violations = new ViolationList();
        
        // Check for building overlarge (more than MAX_DICE dice)
        if (numberOfDice > MAX_DICE) {
            violations.add(RuleViolation.BUILDING_OVERLARGE);
        }
        
        // Check each stack for violations
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                DiceStack stack = building[row][col];
                
                // Check for overlarge stacks (more than MAX_DICE dice in a single stack)
                if (stack.getHeight() > MAX_DICE) {
                    violations.add(RuleViolation.STACK_OVERLARGE);
                }
                
                // Check for descending dice (lower value on top of higher value)
                for (int level = 1; level < stack.getHeight(); level++) {
                    Die lowerDie = stack.getDie(level - 1);
                    Die upperDie = stack.getDie(level);
                    
                    if (upperDie.getFace() < lowerDie.getFace()) {
                        violations.add(RuleViolation.DESCENDING_DICE);
                        break; // One violation of this type is enough
                    }
                }
            }
        }
        
        // Store the violations in the building
        buildingRuleViolations = new ViolationList(violations);
        
        // Update the validity flag
        isValid = !violations.hasViolations();
        
        return new ViolationList(violations);
    }

    /**
     * Calculate the score for glass dice in the building.
     * Glass dice score their face value.
     * 
     * @return The total glass dice score
     */
    public int calculateGlassScore() {
        return getGlassScorer().score();
    }

    /**
     * Calculate the score for stone dice in the building.
     * Stone dice score based on their level: 2/3/5/8 points for levels 1/2/3/4+.
     * 
     * @return The total stone dice score
     */
    public int calculateStoneScore() {
        return getStoneScorer().score();
    }

    /**
     * Calculate the score for wood dice in the building.
     * Wood dice score 2 points per adjacent die.
     * 
     * @return The total wood dice score
     */
    public int calculateWoodScore() {
        return getWoodScorer().score();
    }

    /**
     * Calculate the score for recycled dice in the building.
     * Recycled dice score based on quantity: 2/5/10/15/20/30 points for 1/2/3/4/5/6 dice.
     * 
     * @return The total recycled dice score
     */
    public int calculateRecycledScore() {
        return getRecycledScorer().score();
    }

    /**
     * Count the number of dice of a specific material in the building.
     * 
     * @param material The material type to count
     * @return The number of dice of the specified material
     */
    public int countDiceOfMaterial(Material material) {
        return all(material).size();
    }

    /**
     * Check if the building matches the provided blueprint.
     * 
     * @param blueprint The blueprint to check against
     * @return true if the building matches the blueprint, false otherwise
     */
    public boolean matchesBlueprint(Blueprint blueprint) {
        // First check if the building has any rule violations
        if (buildingRuleViolations.hasViolations()) {
            return false;
        }
        
        // Check each position in the blueprint
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                // Get the expected height from the blueprint
                int expectedHeight = blueprint.getHeight(row, col);
                
                // Get the actual stack height
                int actualHeight = getHeight(row, col);
                
                // If this is a prohibited space in the blueprint (height -1)
                if (expectedHeight == -1) {
                    // There should be no dice here
                    if (actualHeight > 0) {
                        buildingRuleViolations.add(RuleViolation.INVALID_PLACEMENT);
                        return false;
                    }
                } 
                // If there's a target height (1-3), the stack must match it exactly
                else if (expectedHeight > 0) {
                    if (actualHeight != expectedHeight) {
                        return false;
                    }
                }
                // If the blueprint has a 0 (no specification), any height is fine
            }
        }
        
        // If we got here, the building matches the blueprint
        return true;
    }

    /**
     * Get a list of all adjacent dice to a specific die position.
     * 
     * @param row The row of the die
     * @param col The column of the die
     * @param level The level of the die
     * @return List of adjacent dice
     */
    private ArrayList<Die> getAdjacentDice(int row, int col, int level) {
        ArrayList<Die> adjacentDice = new ArrayList<>();
        
        // Check die above (if not at top of stack)
        if (level + 1 < building[row][col].getHeight()) {
            adjacentDice.add(building[row][col].getDie(level + 1));
        }
        
        // Check die below (if not at bottom of stack)
        if (level > 0) {
            adjacentDice.add(building[row][col].getDie(level - 1));
        }
        
        // Check adjacent positions (north, south, east, west)
        // These are dice at the same level in adjacent positions
        
        // North (row - 1, col)
        if (row > 0 && level < building[row-1][col].getHeight()) {
            adjacentDice.add(building[row-1][col].getDie(level));
        }
        
        // South (row + 1, col)
        if (row + 1 < ROWS && level < building[row+1][col].getHeight()) {
            adjacentDice.add(building[row+1][col].getDie(level));
        }
        
        // West (row, col - 1)
        if (col > 0 && level < building[row][col-1].getHeight()) {
            adjacentDice.add(building[row][col-1].getDie(level));
        }
        
        // East (row, col + 1)
        if (col + 1 < COLUMNS && level < building[row][col+1].getHeight()) {
            adjacentDice.add(building[row][col+1].getDie(level));
        }
        
        return adjacentDice;
    }

    /**
     * Check for rule violations in the building.
     * This is an alias for checkViolations() method to maintain a consistent API.
     * 
     * @return A ViolationList containing any violations found
     */
    public ViolationList checkRules() {
        return checkViolations();
    }

    /**
     * Get the face value of a die at the specified position.
     * 
     * @param row The row position (0-2)
     * @param column The column position (0-1)
     * @param level The height level of the die in the stack (0-based)
     * @return The face value of the die, or 0 if no die at the position
     */
    public int getFaceValue(int row, int column, int level) {
        Die die = getDie(row, column, level);
        return die != null ? die.getFace() : 0;
    }

    /**
     * Get the number of dice at the specified position.
     * 
     * @param row The row position (0-2)
     * @param column The column position (0-1)
     * @return The number of dice at that position
     */
    public int getDiceCount(int row, int column) {
        if (row < 0 || row >= ROWS || column < 0 || column >= COLUMNS) {
            return 0; // Invalid position
        }
        return building[row][column].getHeight();
    }

    /**
     * Get the width of the building (number of columns).
     * 
     * @return The number of columns (width)
     */
    public int getWidth() {
        return COLUMNS;
    }

    // These methods are redundant with the get* methods above, but kept
    // for compatibility with existing code that might use them
    
    /**
     * Get a recycled scorer for this building.
     * 
     * @return A recycled scorer for this building
     */
    public RecycledScorer recycledScorer() {
        return getRecycledScorer();
    }

    /**
     * Get a stone scorer for this building.
     * 
     * @return A stone scorer for this building
     */
    public StoneScorer stoneScorer() {
        return getStoneScorer();
    }

    /**
     * Get a glass scorer for this building.
     * 
     * @return A glass scorer for this building
     */
    public GlassScorer glassScorer() {
        return getGlassScorer();
    }

    /**
     * Get a wood scorer for this building.
     * 
     * @return A wood scorer for this building
     */
    public WoodScorer woodScorer() {
        return getWoodScorer();
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "<< EMPTY BUILDING >>";
        }
        
        StringBuilder result = new StringBuilder();
        
        // Row 2 (top section - 3 lines)
        appendThreeLines(result, 2);
        
        // Section divider
        result.append("==+==\n");
        
        // Row 1 (middle section - 3 lines)
        appendThreeLines(result, 1);
        
        // Section divider
        result.append("==+==\n");
        
        // Row 0 (bottom section - 3 lines)
        appendThreeLines(result, 0);
        
        // Remove trailing newline if exists
        if (result.length() > 0 && result.charAt(result.length() - 1) == '\n') {
            result.deleteCharAt(result.length() - 1);
        }
    
        return result.toString();
    }
    
    /**
     * Helper method to append exactly 3 lines for a row section,
     * formatted exactly as in the original file.
     * 
     * @param result StringBuilder to append the formatted section to
     * @param row The row index (0-2)
     */
    private void appendThreeLines(StringBuilder result, int row) {
        // Get dice stacks for this row
        DiceStack leftStack = building[row][0];
        DiceStack rightStack = building[row][1];
        
        // IMPORTANT: The dice in the stack are stored from bottom to top,
        // but we need to display them from top to bottom in the output
        ArrayList<Die> leftDice = leftStack.getDice();
        ArrayList<Die> rightDice = rightStack.getDice();

        // Calculate the maximum height of the two stacks
        // Determine the maximum height of either stack (limited to 3 for consistent formatting)
        int maxHeight = Math.max(Math.max(leftDice.size(), rightDice.size()), 3);
        
        // Always show exactly 3 lines per section
        for (int i = 0; i < maxHeight; i++) {
            String leftCell = "--";
            String rightCell = "--";
            
            // Calculate the index in the dice list (if any)
            // First line (i=0) has highest dice in stack, if any
            int leftIndex = leftDice.size() - maxHeight + i;
            int rightIndex = rightDice.size() - maxHeight + i;
            
            // If there's a die at this position, get its string representation
            if (leftIndex >= 0 && leftIndex < leftDice.size()) {
                leftCell = leftDice.get(leftIndex).toString();
            }
            
            if (rightIndex >= 0 && rightIndex < rightDice.size()) {
                rightCell = rightDice.get(rightIndex).toString();
            }
            
            // Append the formatted line
            result.append(leftCell).append("|").append(rightCell).append("\n");
        }
    }

}