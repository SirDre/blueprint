package main.building;

import java.util.ArrayList;

import main.violations.RuleViolation;
import main.violations.ViolationList;

/**
 * DiceStack - tracks rule violations that may occur during construction.
 * <p>
 * A DiceStack is a group of die objects placed in order, from the bottom to the top. 
 * The building consists of a 3x2 grid of DiceStacks. 
 * The building consists of a 3x2 grid of DiceStacks. 
 * Each DiceStack potentially contains multiple dice, 
 * although placement rules of the game apply:
 * <p>
 * When represented as a string, each die in the stack is displayed from bottom to top,
 * with each die on its own line. For example, "W1\nG3\nS2" represents a stack with a Wood die
 * with face value 1 at the bottom, a Glass die with face value 3 in the middle, and a Stone die
 * with face value 2 at the top.
 */
public class DiceStack {
    private ArrayList<Die> dieStackArrayList; // arrayList to hold the dice in this DiceStack, bottom to top
    private int height; // number of dice in this stack
    private ViolationList violationList; // track rule violations (if any) in this DiceStack

    /**
     * Default constructor - Initializes an empty DiceStack with no violations.
     * <p>
     * Initializes an empty stack of dice and creates a new ViolationList.
     */
    public DiceStack() {
        this.dieStackArrayList = new ArrayList<>();
        this.violationList = new ViolationList();
        this.height = 0;
    }

    /**
     * Copy constructor. Creates a deep copy of another DiceStack.
     * 
     * @param diceStack the DiceStack to copy
     */
    public DiceStack(DiceStack diceStack) {
        this.dieStackArrayList = new ArrayList<>(); // create new instances

        // copy each die from the original stack
        for (int i = 0; i < diceStack.dieStackArrayList.size(); i++) {
            Die die = diceStack.dieStackArrayList.get(i);

     
            if (die != null) {
                this.dieStackArrayList.add(new Die(die)); // deep copy
                 
            } 
        }
        // copy the height and violation list
        this.violationList = new ViolationList(diceStack.violationList);
        this.height = diceStack.height;
    }

    /**
     * add(Die addDie) -
     * Adds the provided Die to the top of this DiceStack.
     * 
     * DESCENDING_DICE - there are one or more Die in this stack that have
     * descending faces STACK_OVERLARGE - stack has > 6 dice in it
     * 
     * @param addDie the Die to add to the top of the stack
     */
    public void add(Die addDie) {
        if (addDie == null) {
            throw new IllegalArgumentException("<< DIE CANNOT BE NULL >>");
        }
        // Add the die to the stack
        dieStackArrayList.add(addDie);
        height++;

        // check for STACK_OVERLARGE violation
        if (height > Building.MAX_DICE) {
            violationList.add(RuleViolation.STACK_OVERLARGE);
        }

        // check for DESCENDING_DICE violation
        if (height >= Building.MAX_COLS) {
            Die lower = dieStackArrayList.get(height - 2); // Get the die below the newly added one
            Die upper = dieStackArrayList.get(height - 1); // Get the newly added die

            // According to the rulebook: dice can be placed on a die of equal or lower value
            // So it's a violation if the lower die has a HIGHER value than the upper die
            if (lower.getFace() > upper.getFace()) {
                violationList.add(RuleViolation.DESCENDING_DICE);
            }
        }
    }

    /*
     * Returns true if there are no Die in this DiceStack.
     * 
     * @return true if this DiceStack is empty, false otherwise
     */
    public boolean isEmpty() {
        return dieStackArrayList.isEmpty();
    }

    /**
     * isValid() -
     * This DiceStack can have the following RuleViolations: DESCENDING_DICE - there
     * are one or more Die in this stack that have descending faces STACK_OVERLARGE
     * stack has > 6 dice in it
     * 
     * @return true if this DiceStack has no violations, false otherwise
     */
    public boolean isValid() {
        return !violationList.hasViolations();
    }

    /**
     * getDie(int) -
     * The integer is the level being queried. If there is no Die at the given
     * level, null is returned; otherwise, a reference to the Die at that level is
     * returned.
     * 
     * @param level the level in the stack to query (0-based, bottom up)
     * @return Die at the specified level, or null if no Die exists at that level
     */
    public Die getDie(int level) {
        if (level < 0 || level >= height) {
            return null;
        }
        return dieStackArrayList.get(level);
    }

    /*
     * getDice() -
     * Returns an ArrayList holding the Die in this DiceStack. The Die at the bottom
     * of the DiceStack is at index 0 of the ArrayList. The ArrayList might be
     * empty. Make sure this method returns a NEW ArrayList with the necessary dice
     * and not a reference to the field.
     * 
     * @return a new ArrayList containing all the Die in this DiceStack
     */
    public ArrayList<Die> getDice() {
        return new ArrayList<>(dieStackArrayList); // to prevent modification of the internal field
    }

    /*
     * getHeight() -
     * Returns the number of dice in this DiceStack.
     * @return the height of this DiceStack
     */
    public int getHeight() {
        return height;
    }

    /*
     * getViolations()
     * Returns a COPY of the ViolationList field.
     */
    public ViolationList getViolations() {
        return new ViolationList(violationList);
    }

    /*
     * toString() -
     * Returns the number of dice in this DiceStack.
     * @return a string representation of this DiceStack
     */
    @Override
    public String toString() {
        if (isEmpty()) {
            return "[]";
        }

        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < dieStackArrayList.size(); i++) {
            result.append(dieStackArrayList.get(i).toString());
            if (i < dieStackArrayList.size() - 1) {
                result.append(" ");
            }
        }
        result.append("]");
        return result.toString();
    }

}