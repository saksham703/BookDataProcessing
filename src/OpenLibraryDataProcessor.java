import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class OpenLibraryDataProcessor {

    private static final int BUFFER_SIZE = 1024 * 1024; // 1MB buffer
    private static final int PROGRESS_INTERVAL = 100_000;
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        new OpenLibraryDataProcessor().process(
                "ol_dump_editions_2026-04-30.txt",
                "books_clean.csv"
        );
    }

    public void process(String inputFile, String outputFile) throws IOException {

        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(new FileInputStream(inputFile), StandardCharsets.UTF_8),
                        BUFFER_SIZE);

                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8),
                        BUFFER_SIZE)
        ) {

            // CSV Header
            writer.write("openlibrary_id,title,author,publish_year,pages,isbn,cover_url,openlibrary_url,work_url\n");

            String line;
            long count = 0;

            while ((line = reader.readLine()) != null) {
                try {
                    // Split tab-separated line
                    String[] parts = line.split("\t", -1);
                    if (parts.length == 0) continue;

                    String jsonStr = parts[parts.length - 1].trim();
                    if (jsonStr.isEmpty()) continue;

                    JsonNode json = mapper.readTree(jsonStr);

                    String key = getText(json, "key");
                    String title = getText(json, "title").trim();

                    // Skip invalid records
                    if (title.isEmpty()) continue;
                    if (!json.has("isbn_13") && !json.has("isbn_10")) continue;

                    // Extract ID safely
                    String id = key.replaceAll(".*/", "");

                    // Authors
                    String author = "";
                    if (json.has("authors") && json.get("authors").isArray()) {
                        StringBuilder sb = new StringBuilder();
                        for (JsonNode a : json.get("authors")) {
                            if (sb.length() > 0) sb.append("|");
                            sb.append(a.get("key").asText().replaceAll(".*/", ""));
                        }
                        author = sb.toString();
                    }

                    // Publish year
                    String publishYear = extractYear(getText(json, "publish_date"));

                    // Pages
                    String pages = json.has("number_of_pages")
                            ? json.get("number_of_pages").asText()
                            : "";

                    // ISBN
                    String isbn = "";
                    if (json.has("isbn_13") && json.get("isbn_13").size() > 0) {
                        isbn = json.get("isbn_13").get(0).asText();
                    } else if (json.has("isbn_10") && json.get("isbn_10").size() > 0) {
                        isbn = json.get("isbn_10").get(0).asText();
                    }

                    // Cover URL
                    String coverUrl = "";
                    if (json.has("covers") && json.get("covers").size() > 0) {
                        String coverId = json.get("covers").get(0).asText();
                        coverUrl = "https://covers.openlibrary.org/b/id/" + coverId + "-M.jpg";
                    }

                    // Open Library URL
                    String openLibraryUrl = "https://openlibrary.org/books/" + id;

                    // Work URL
                    String workUrl = "";
                    if (json.has("works") && json.get("works").size() > 0) {
                        String workId = json.get("works").get(0).get("key")
                                .asText().replaceAll(".*/", "");
                        workUrl = "https://openlibrary.org/works/" + workId;
                    }

                    // Write to CSV
                    writer.write(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s\n",
                            escape(id),
                            escape(title),
                            escape(author),
                            escape(publishYear),
                            pages,
                            escape(isbn),
                            escape(coverUrl),
                            escape(openLibraryUrl),
                            escape(workUrl)
                    ));

                    count++;

                    if (count % PROGRESS_INTERVAL == 0) {
                        System.out.println("Processed: " + count);
                    }

                } catch (Exception e) {
                    // Skip bad lines silently (can log if needed)
                }
            }

            System.out.println("DONE. Total processed: " + count);
        }
    }

    private String getText(JsonNode node, String field) {
        return node.has(field) ? node.get(field).asText() : "";
    }

    private String extractYear(String date) {
        if (date == null || date.isEmpty()) return "";
        String[] parts = date.split("[^0-9]+");
        for (String p : parts) {
            if (p.length() == 4) return p;
        }
        return "";
    }

    private String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}