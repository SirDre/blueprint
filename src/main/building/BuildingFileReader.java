package main.building;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;
import main.space.Space;
import main.space.Row;
import main.exceptions.checked.InvalidBuildingException;
import main.logging.SimpleLogger;
import main.space.Col;

/**
 * BuildingFileReader - reads a building from a file. The format of the file
 * building-01.txt is: [row.1] col.1 = "G3"
 * 
 * [row.2]
 * 
 * [row.3]
 * 
 * 
 * Where: - Each [row.X] indicates the start of a new row section - col.Y = "XZ"
 * entries specify a die at column Y with material X and face value Z
 */
public class BuildingFileReader {

    /**
     * BuildingFileReader() - Private constructor to prevent instantiation
     */
    private BuildingFileReader() {
        // Private constructor to prevent instantiation
    }

    /**
     * Loads a building from the specified file path in the format:
     * [row.1] col.1 = "G3"
     * 
     * [row.2]
     * 
     * [row.3]
     * 
     * @param filenamePath the path to the building file
     * @return a Building object constructed from the file contents
     * @throws InvalidBuildingException if the file cannot be read or has an invalid
     *                                  format
     */
    public static Building load(String filenamePath) throws FileNotFoundException, InvalidBuildingException {
        SimpleLogger logger = new SimpleLogger();
        return load(filenamePath, logger);
    }

    /**
     * Loads a building from the specified file path in the new format: [row.1]
     * col.1 = "G3"
     * 
     * [row.2]
     * 
     * [row.3]
     * 
     * @param filenamePath the path to the building file
     * @return a Building object constructed from the file contents
     * @throws IOException if the file cannot be read or has an invalid format
     */
    public static Building load(String filenamePath, SimpleLogger logger) throws FileNotFoundException, InvalidBuildingException {
        Building building = new Building();

        // Read the file and populate the building with scanner
        Scanner scanner = new Scanner(new File(filenamePath)); // throws FileNotFoundException

        int currentRow = 0;

        // Read each line of the file
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim(); // Trim leading/trailing whitespace

            // Check if the line is empty
            if (!line.isEmpty()) {

                // Check if the line is a row header
                if (line.startsWith("[row.") && line.endsWith("]")) {

                    // Extract the row number
                    String rowNumberStr = line.substring(5, line.length() - 1);

                    currentRow = Integer.parseInt(rowNumberStr);
                    if (currentRow < 1 || currentRow > Building.MAX_ROWS) {
                        throw new InvalidBuildingException("<< INVALID ROW NUMBER >>");
                    }

                } else if (line.startsWith("col.")) {

                    // Extract the column number and die information
                    int equalsPos = line.indexOf('=');

                    // Check if the line contains an equals sign
                    if (equalsPos != -1) {

                        // Extract the column number and die information
                        String colPart = line.substring(0, equalsPos).trim();
                        String valuePart = line.substring(equalsPos + 1).trim();

                        // Check if the column number is valid
                        if (colPart.startsWith("col.")) {

                            // Extract the column number
                            String colNumberStr = colPart.substring(4).trim();

                            if (currentRow < 1 || currentRow > Building.MAX_ROWS) {
                                throw new InvalidBuildingException("<< INVALID ROW NUMBER >>");
                            } else {

                                int column = Integer.parseInt(colNumberStr);

                                // Check if the column number is valid
                                if (column < 1 || column > Building.MAX_COLS) {
                                    throw new InvalidBuildingException("<< INVALID COLUMN NUMBER >>");
                                }

                                // Check if the value part is in the correct format
                                if (valuePart.startsWith("\"") && valuePart.endsWith("\"")) {
                                    String diceStr = valuePart.substring(1, valuePart.length() - 1);
                                    String[] diceArr = diceStr.split(" ");

                                    // For each die in the list (from left to right = bottom to top)
                                    for (String dieCode : diceArr) {
                                        // Check if the die code is in the correct format
                                        if (dieCode.length() == 2) {
                                            Die die = new Die(dieCode);
                                            Space space = Space.from(Row.at(currentRow), Col.at(column));
                                            building.add(die, space);
                                        }
                                    }

                                } else {
                                    logger.log("The value is incorrect format.");
                                }
                            }
                        }
                    } else {
                        logger.log("The line do not contain equals sign.");
                    }
                } else {
                    logger.log("The line is not a column header.");
                }
            } else {
                logger.log("The line is empty.");
            }

        }

        // Close the scanner
        scanner.close();

        // Check for rule violations
        building.getViolations();

        return building;
    }
}