package main.blueprint;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import main.building.Building;

/**
 * Reads a blueprint from a file.
 */
public class BlueprintFileReader {

    /**
     * Private constructor to prevent instantiation
     */
    private BlueprintFileReader() {
        // This constructor is private to prevent instantiation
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
        List<String> lines = new ArrayList<>();

        BufferedReader reader = new BufferedReader(new FileReader(filenamePath));
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.isEmpty()) {
                lines.add(line);
            }
        }

        reader.close();

        if (lines.isEmpty()) {
            throw new Exception("<< EMPTY BLUEPRINT >>");
        }

        // A blueprint should be exactly 3 lines
        if (lines.size() < Building.MAX_ROWS) {
            throw new Exception("<< BLUEPRINT MUST CONTAIN AT LEAST 3 LINES >>");
        }

        // Get the first 3 lines to form the blueprint
        StringBuilder blueprintBuilder = new StringBuilder();
        for (int i = 0; i < Building.MAX_ROWS; i++) {
            blueprintBuilder.append(lines.get(i));
            if (i < Building.MAX_ROWS - 1) {
                blueprintBuilder.append("\n");
            }
        }

        return new Blueprint(blueprintBuilder.toString());
    }
}