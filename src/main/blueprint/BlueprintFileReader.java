package main.blueprint;

import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

import main.building.Building;

/**
 * load(String) - Loads a blueprint from the specified file path. The blueprint
 * should be a 3x2 grid represented as 3 lines in the file. Each line should
 * contain characters, which can be:
 * - X: represents a forbidden space
 * - 1, 2, or 3: represents a target height for dice
 * 
 * @param filenamePath the path to the blueprint file
 * @return a Blueprint object constructed from the file contents
 * @throws Exception if the file cannot be read or has an invalid format
 */
public class BlueprintFileReader {

    /**
     * Private constructor to prevent instantiation
     */    
    private BlueprintFileReader() {
        // Private constructor to prevent instantiation
    }

    /**
     * load(String) - Loads a blueprint from the specified file path. The blueprint
     * should be a 3x2 grid represented as 3 lines in the file. Each line should
     * contain characters, which can be:
     * - X: represents a forbidden space
     * - 1, 2, or 3: represents a target height for dice
     * 
     * @param filenamePath the path to the blueprint file
     * @return a Blueprint object constructed from the file contents
     * @throws Exception if the file cannot be read or has an invalid format
     */    
    public static Blueprint load(String filenamePath) throws Exception {
        
        ArrayList<String> lines = new ArrayList<>();
        
        // use a scanner to read the file
        Scanner scanner = new Scanner(new File(filenamePath));
        // Read each line of the file
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (!line.isEmpty()) {
                lines.add(line);
            }
        }

        // Close the scanner
        scanner.close();

        // Check if the blueprint is empty or has less than 3 lines
        if (lines.isEmpty()) {
            throw new Exception("<< EMPTY BLUEPRINT >>");
        }
        // Check if the blueprint has less than 3 lines
        if (lines.size() < Building.MAX_ROWS) {
            throw new Exception("<< BLUEPRINT MUST CONTAIN AT LEAST 3 LINES >>");
        }


                
        // Construct the blueprint from the lines
        StringBuilder blueprintBuilder = new StringBuilder();
        for (int i = 0; i < Building.MAX_ROWS; i++) {
            blueprintBuilder.append(lines.get(i));
            if (i < Building.MAX_ROWS - 1) {
                blueprintBuilder.append("\n");
            }
        }
        // Return the blueprint
        return new Blueprint(blueprintBuilder.toString());
    }
}