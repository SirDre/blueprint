package main.building;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.List;

import main.space.Space;
import main.space.Row;
import main.exceptions.checked.InvalidBuildingException;
import main.logging.Loggable;
import main.logging.SimpleLogger;
import main.space.Col;
import main.space.Position.DicePosition;

/**
 * BuildingFileReader - 
 * reads a building from a file.
 * 
 */
public class BuildingFileReader {

    /**
     * Private constructor to prevent instantiation
     */
    private BuildingFileReader() {
        // Private constructor to prevent instantiation
    }

    /**
     * Loads a building from the specified file path
     * 
     * @param filenamePath the path to the building file
     * @return a Building object constructed from the file contents
     * @throws FileNotFoundException if the file cannot be found
     * @throws InvalidBuildingException if the building is invalid
     */
    public static Building load(String filenamePath) throws FileNotFoundException, InvalidBuildingException {
        SimpleLogger logger = new SimpleLogger();
        return load(filenamePath, logger);
    }

    /**
     * Loads a building from the specified file path with logging
     * 
     * @param filenamePath the path to the building file
     * @param logger the logger to use
     * @return a Building object constructed from the file contents
     * @throws FileNotFoundException if the file cannot be found
     * @throws InvalidBuildingException if the building is invalid
     */
    public static Building load(String filenamePath, Loggable logger)
            throws FileNotFoundException, InvalidBuildingException {
        Building building = new Building();
        boolean hasViolations = false;

        // Parse file and collect dice for each position
        List<DicePosition> dicePositions = parseFile(filenamePath);
        
        // Add dice to the building
        for (DicePosition pos : dicePositions) {
            int row = pos.getRow();
            int col = pos.getCol();
            List<Die> dice = pos.getDice();
            
            // Add each die in the stack from bottom to top
            for (Die die : dice) {
                Space space = Space.from(Row.at(row), Col.at(col));
                int level = building.getHeight(row - 1, col - 1) + 1;
                
                try {
                    building.add(die, space);
                } catch (InvalidBuildingException e) {
                    // Log the exception with the expected message format
                    String logMessage = String.format(
                        "Error when adding %s at [%d,%d] to level %d. %s",
                        die.toString(), row, col, level, e.getMessage());
                    logger.log(logMessage);
                    hasViolations = true;
                }
            }
        }

        // Check for rule violations
        building.getViolations();
        
        // If there were violations during loading, throw an exception
        if (hasViolations) {
            throw new InvalidBuildingException("The building has violations, check the log for details.");
        }

        return building;
    }
    
    /**
     * Parse the building file and extract dice positions
     */
    private static List<DicePosition> parseFile(String filenamePath) throws FileNotFoundException {
        List<DicePosition> positions = new ArrayList<>();
        Scanner scanner = new Scanner(new File(filenamePath));
        
        int currentRow = 0;
        
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            
            if (line.isEmpty()) {
                continue;
            }
            
            // Parse row header
            if (line.startsWith("[row.") && line.endsWith("]")) {
                String rowNumberStr = line.substring(5, line.length() - 1);
                try {
                    currentRow = Integer.parseInt(rowNumberStr);
                    
                    if (currentRow < 1 || currentRow > Building.MAX_ROWS) {
                        throw new IllegalArgumentException("Invalid row number: " + currentRow);
                    }
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid row number format: " + rowNumberStr);
                }
            } 
            // Parse column entry
            else if (line.startsWith("col.")) {
                int equalsPos = line.indexOf('=');
                
                if (equalsPos == -1) {
                    continue;
                }
                
                String colPart = line.substring(0, equalsPos).trim();
                String valuePart = line.substring(equalsPos + 1).trim();
                
                // Extract column number
                if (!colPart.startsWith("col.")) {
                    continue;
                }
                
                String colNumberStr = colPart.substring(4).trim();
                int column;
                
                try {
                    column = Integer.parseInt(colNumberStr);
                    
                    if (column < 1 || column > Building.MAX_COLS) {
                        throw new IllegalArgumentException("Invalid column number: " + column);
                    }
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid column number format: " + colNumberStr);
                }
                
                // Extract dice values
                if (valuePart.startsWith("\"") && valuePart.endsWith("\"")) {
                    String diceStr = valuePart.substring(1, valuePart.length() - 1);
                    String[] diceArr = diceStr.split(" ");
                    
                    DicePosition position = new DicePosition(currentRow, column);
                    
                    // Parse each die in the stack
                    for (String dieCode : diceArr) {
                        if (dieCode.length() == 2) {
                            try {
                                Die die = new Die(dieCode);
                                position.addDie(die);
                            } catch (Exception e) {
                                // Skip invalid dice
                            }
                        }
                    }
                    
                    positions.add(position);
                }
            }
        }
        
        scanner.close();
        return positions;
    }
}