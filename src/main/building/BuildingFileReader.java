package main.building;

import java.io.File;
import java.util.Scanner;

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
     * Loads a building from the specified file path in the new format: [row.1]
     * col.1 = "G3"
     * 
     * [row.2]
     * 
     * [row.3]
     * 
     * @param filenamePath the path to the building file
     * @return a Building object constructed from the file contents
     * @throws Exception if the file cannot be read or has an invalid format
     */
    public static Building load(String filenamePath) throws Exception {
        Building building = new Building();

        // Read the file and populate the building with scanner
        Scanner scanner = new Scanner(new File(filenamePath)); // throws FileNotFoundException

        int currentRow = -1;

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
                        throw new Exception("<< INVALID ROW NUMBER >>");
                    }

                } else if (currentRow >= 1 && currentRow <= Building.MAX_ROWS && line.startsWith("col.")) {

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
                                throw new Exception("<< INVALID ROW NUMBER >>");
                            } else {

                                int column = Integer.parseInt(colNumberStr);
                                
                                // Check if the column number is valid
                                if (valuePart.startsWith("\"") && valuePart.endsWith("\"")) {
                                    
                                    // Extract the die information
                                    String diceStr = valuePart.substring(1, valuePart.length() - 1);
                                    String[] diceArr = diceStr.split(" ");

                                    for (String dieCode : diceArr) {
                                        
                                        if (dieCode.length() == 2) {
                                            char materialChar = dieCode.charAt(0);
                                            char faceChar = dieCode.charAt(1);

                                            if (Character.isDigit(faceChar) && faceChar >= '1' && faceChar <= '6') {
                                                int faceValue = Character.getNumericValue(faceChar);

                                                if (materialChar == 'W' || materialChar == 'G' || materialChar == 'R'
                                                        || materialChar == 'S') {

                                                    Material material = null;

                                                    // Determine the material based on the character
                                                    if (materialChar == 'W') {
                                                        material = Material.WOOD;
                                                    } else if (materialChar == 'G') {
                                                        material = Material.GLASS;
                                                    } else if (materialChar == 'R') {
                                                        material = Material.RECYCLED;
                                                    } else if (materialChar == 'S') {
                                                        material = Material.STONE;
                                                    }

                                                    // Add the die to the building
                                                    Die die = new Die(material, faceValue);
                                                    building.add(die, currentRow, column);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

        }

        // Close the scanner
        scanner.close();

        // Check for rule violations
        building.getViolations();

        return building;
    }
}