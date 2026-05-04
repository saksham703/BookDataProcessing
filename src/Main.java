/**
 * Main Entry Point for Open Library Data Processing
 */
public class Main {
    public static void main(String[] args) {
        // Use absolute path to 55GB file from Downloads
        String inputFilePath = "C:\\Users\\saksh\\Downloads\\ol_dump_editions_2026-04-30.txt";
        String outputCSVPath = "output/books_clean.csv";
        try {
            OpenLibraryDataProcessor processor = new OpenLibraryDataProcessor();
            processor.process(inputFilePath, outputCSVPath);
            System.out.println("✅ Processing completed successfully!");
        } catch (Exception e) {
            System.err.println("❌ Error during processing: " + e.getMessage());
            e.printStackTrace();
        }
    }
}