package crs.service;

import java.io.IOException;

/**
 * Interface for classes that can export data to files.
 * Used for exporting reports in different formats.
 */
public interface IExportable {

    /**
     * Export data to PDF format.
     * 
     * @param filePath The file path to write to
     * @throws IOException If an error occurs during export
     */
    void exportToPdf(String filePath) throws IOException;

    /**
     * Export data to CSV format.
     * 
     * @param filePath The file path to write to
     * @throws IOException If an error occurs during export
     */
    void exportToCsv(String filePath) throws IOException;

    /**
     * Get a text version of the data.
     * 
     * @return The formatted text
     */
    String toFormattedText();
}
