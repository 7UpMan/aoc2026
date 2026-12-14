package common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * General helper methods that don't belong to any other class.
 */
public class Tools {

    private Tools() {
        // Prevent instantiation
    }

    /**
     * Write the given text to a file as UTF-8, replacing anything already in it.
     * As this is only used for debugging, a failure does not stop the program;
     * a warning is printed to stderr instead.
     *
     * @param fileName file to write to
     * @param text     text to write
     */
    public static void writeFile(String fileName, String text) {
        try {
            // Opens, writes and closes the file in one go
            Files.writeString(Path.of(fileName), text);
        } catch (IOException ex) {
            System.err.printf("Could not write %s: %s%n", fileName, ex);
        }
    }

}
