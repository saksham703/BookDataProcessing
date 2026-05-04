╔════════════════════════════════════════════════════════════════════════════════╗
║                       BOOK DATA PROCESSOR - SETUP GUIDE                      ║
│                    Process 55GB Open Library Dataset to CSV                   │
╚════════════════════════════════════════════════════════════════════════════════╝

📋 TABLE OF CONTENTS
====================
1. Project Structure
2. Dependencies Setup
3. Input File Preparation
4. Running in IntelliJ IDEA
5. How the Program Works (Beginner-Friendly Explanation)
6. Output
7. Performance Tips
8. Troubleshooting


═══════════════════════════════════════════════════════════════════════════════════
1. PROJECT STRUCTURE
═══════════════════════════════════════════════════════════════════════════════════

Your project folder should look like this:

BookDataProcessing/
├── pom.xml                           ← Maven configuration (dependencies)
├── BookDataProcessing.iml            ← IntelliJ project configuration
├── src/
│   ├── Main.java                     ← Entry point (runs the processor)
│   └── OpenLibraryDataProcessor.java ← Main processing logic
├── data/                             ← CREATE THIS FOLDER manually
│   └── ol_dump_editions_2026-04-30.txt  ← Put the downloaded file here
└── output/                           ← Will be created automatically
    └── books_clean.csv               ← Output file (generated)


═══════════════════════════════════════════════════════════════════════════════════
2. DEPENDENCIES SETUP
═══════════════════════════════════════════════════════════════════════════════════

✅ STEP 1: Configure Maven in IntelliJ
------------------------------------
1. Open IntelliJ IDEA
2. File → Project Structure → Project Settings
3. Confirm that:
   - Project SDK: Java 21 (or higher)
   - Project Language Level: 21

✅ STEP 2: Let Maven Download Dependencies
------------------------------------
The pom.xml file already includes Jackson dependencies:
- jackson-databind (JSON parsing)
- jackson-annotations
- jackson-core

When you first open the project or build it, IntelliJ will automatically:
1. Download all dependencies from Maven Central Repository
2. Store them in your local .m2 cache
3. Make them available to the project

✅ STEP 3: Rebuild Project
------------------------------------
1. Press Ctrl+Shift+F9 (or Build → Rebuild Project)
2. Wait for the build to complete
3. You should see "BUILD SUCCESS" in the console

If you see compilation errors like "cannot find symbol" for Jackson classes,
it means dependencies haven't been downloaded yet. Try:
1. File → Invalidate Caches → Invalidate and Restart
2. Then rebuild the project


═══════════════════════════════════════════════════════════════════════════════════
3. INPUT FILE PREPARATION
═══════════════════════════════════════════════════════════════════════════════════

📥 STEP 1: Download the Data File
-----------------------------------
1. File name: ol_dump_editions_2026-04-30.txt
2. Size: ~55GB (after extracting from .gz)
3. Download from: https://openlibrary.org/developers/dumps

📁 STEP 2: Extract the File
-----------------------------------
The file comes as: ol_dump_editions_2026-04-30.txt.gz

If using Windows:
- 7-Zip: Right-click → 7-Zip → Extract Here
- WinRAR: Right-click → Extract to ol_dump_editions_2026-04-30/
- Or use: tar -xzf ol_dump_editions_2026-04-30.txt.gz

⚠️  WARNING: This will create a 55GB file! Make sure you have sufficient disk space.

📂 STEP 3: Place the File in Project
-----------------------------------
1. Create a "data" folder in your project root:
   C:\Users\saksh\IdeaProjects\BookDataProcessing\data\

2. Place the extracted file there:
   C:\Users\saksh\IdeaProjects\BookDataProcessing\data\ol_dump_editions_2026-04-30.txt

Your structure should now be:
BookDataProcessing/
├── pom.xml
├── src/
│   ├── Main.java
│   └── OpenLibraryDataProcessor.java
└── data/
    └── ol_dump_editions_2026-04-30.txt  ← File placed here


═══════════════════════════════════════════════════════════════════════════════════
4. RUNNING IN INTELLIJ IDEA
═══════════════════════════════════════════════════════════════════════════════════

✅ OPTION 1: Run from IDE (Recommended for Testing)
-----------------------------------------------------
1. Open Main.java in IntelliJ
2. Click the green play button (▶) next to the "public static void main" method
   OR press Shift+F10
3. The program will start in the built-in terminal
4. You'll see progress updates every 100,000 lines processed

⏱️  Expected Time: 1-2 hours for 55GB file (depending on disk speed)

✅ OPTION 2: Run from Terminal (For Large Files)
-----------------------------------------------------
If running from IDE is slow, use command line:

1. Open Terminal (press Alt+F12 in IntelliJ)
2. Run these commands:

   # Build the project
   mvn clean package

   # Run the program
   mvn exec:java -Dexec.mainClass=Main

✅ STEP: Configure File Paths (If Needed)
-----------
If you placed your files in different locations, edit Main.java:

1. Open Main.java
2. Find these lines:
   
   String inputFilePath = "data/ol_dump_editions_2026-04-30.txt";
   String outputCSVPath = "output/books_clean.csv";

3. Replace with your actual file paths (use absolute paths for safety):

   String inputFilePath = "C:/Users/saksh/IdeaProjects/BookDataProcessing/data/ol_dump_editions_2026-04-30.txt";
   String outputCSVPath = "C:/Users/saksh/IdeaProjects/BookDataProcessing/output/books_clean.csv";

Note: Use forward slashes (/) or double backslashes (\\) in Java strings


═══════════════════════════════════════════════════════════════════════════════════
5. HOW THE PROGRAM WORKS (Beginner-Friendly Explanation)
═══════════════════════════════════════════════════════════════════════════════════

🎯 What Does This Program Do?
==============================

The Open Library data file contains millions of book records in a specific format.
Your program reads this HUGE file and extracts useful information into a clean CSV.

📄 INPUT FILE FORMAT
--------------------
Each line looks like this:

    /type/edition [TAB] /books/OLxxxM [TAB] revision [TAB] timestamp [TAB] {JSON DATA}
    
Example:
    /type/edition	/books/OL123M	123	2024-01-01T00:00:00.000000	{"key":"/books/OL...","title":"Book Title",...}

The last column contains the JSON with book information.


🔄 PROCESSING STEPS
-------------------

Step 1️⃣: Read File Line-by-Line
         ├─ Opens the input file
         ├─ Reads it line by line (NOT all at once!)
         └─ This is memory-efficient = can handle 55GB file

Step 2️⃣: Split Each Line
         ├─ Splits by TAB character (\t)
         └─ Extracts the JSON part (last column)

Step 3️⃣: Parse JSON
         ├─ Uses Jackson library to parse JSON
         ├─ Extracts fields:
         │  ├─ key → openlibrary_id (e.g., "OL123M")
         │  ├─ title → book title
         │  ├─ authors → list of author keys (joined by |)
         │  ├─ publish_date → extract year
         │  ├─ number_of_pages → page count
         │  └─ isbn_13 or isbn_10 → ISBN
         └─ Skips if JSON parsing fails

Step 4️⃣: Validate Data
         ├─ Checks if title is empty → Skip
         ├─ Checks if ISBN is missing → Skip
         └─ Otherwise → Write to CSV

Step 5️⃣: Write to CSV
         ├─ Creates output/books_clean.csv
         ├─ Writes headers: openlibrary_id,title,author,publish_year,pages,isbn
         └─ Appends valid records as CSV rows

Step 6️⃣: Print Progress
         └─ Every 100,000 records: shows statistics


📊 EXAMPLE PROCESS
------------------

INPUT FILE (each line):
    /type/edition	/books/OL1M	1	2024-01-01	{"key":"/books/OL1M","title":"The Great Gatsby","authors":[{"key":"/authors/OL1A"}],"isbn_10":["0743273567"],"number_of_pages":180,"publish_date":"1925"}

EXTRACTED DATA:
    ├─ openlibrary_id: OL1M
    ├─ title: The Great Gatsby
    ├─ author: OL1A
    ├─ publish_year: 1925
    ├─ pages: 180
    └─ isbn: 0743273567

OUTPUT CSV ROW:
    OL1M,The Great Gatsby,OL1A,1925,180,0743273567


🎓 KEY CONCEPTS FOR BEGINNERS
------------------------------

1. BUFFERED READING
   - Normal: Opens file → Reads everything → Processes
   - Buffered: Opens file → Reads chunks → Processes → Repeats
   - Benefit: Huge files can be processed efficiently!
   - Buffer Size: 1MB (you read 1MB at a time, not 55GB at once)

2. JSON PARSING
   - JSON: {"key":"value","array":[1,2,3]}
   - Jackson: Reads JSON and converts to Java objects
   - You check: if (json.has("title")) → extract the title

3. CSV FORMAT
   - CSV: Comma-separated values
   - Each row: openlibrary_id,title,author,...
   - With commas in data: "Title with, comma"

4. ERROR HANDLING
   - try-catch: If JSON parsing fails, skip and continue
   - Program never crashes, just skips bad records

5. MEMORY EFFICIENCY
   - Doesn't load entire 55GB into RAM
   - Process one line at a time
   - Output to disk (CSV file)
   - Result: Your 16GB RAM can handle this!


═══════════════════════════════════════════════════════════════════════════════════
6. OUTPUT
═══════════════════════════════════════════════════════════════════════════════════

📄 Output File: output/books_clean.csv
---
This CSV file will contain:

openlibrary_id,title,author,publish_year,pages,isbn
OL1M,The Great Gatsby,OL1A,1925,180,0743273567
OL2M,1984,OL2A|OL3A,1949,328,9780451524935
OL3M,To Kill a Mockingbird,OL4A,1960,336,9780061120084

Fields:
- openlibrary_id: Book ID from Open Library (e.g., OL123M)
- title: Book title
- author: Author IDs separated by | (e.g., OL1A|OL2A for multiple authors)
- publish_year: Year extracted from publish_date (e.g., 1925)
- pages: Number of pages
- isbn: ISBN-13 (preferred) or ISBN-10 (fallback)

📊 Console Output:
--
Starting Open Library Data Processing...
Input:  data/ol_dump_editions_2026-04-30.txt
Output: output/books_clean.csv
----------------
Progress: 100,000 lines | 25,485 written | 74,515 skipped
Progress: 200,000 lines | 50,234 written | 149,766 skipped
...
Progress: 1,000,000 lines | 285,342 written | 714,658 skipped
...
Processing Complete!
Lines processed: 33,111,111
Records written: 8,845,632
Records skipped: 24,265,479
Errors: 10
Duration: 3600 seconds
Speed: 9,197 lines/sec


═════════════════════════════════════════════════════════════════════════════��═════
7. PERFORMANCE TIPS
═══════════════════════════════════════════════════════════════════════════════════

⚡ Speed Up Processing
--------------------
1. Disable IDE inspection while running:
   - File → Settings → Editor → Inspections
   - Disable unnecessary inspections

2. Run with maximum heap memory:
   - Edit Main.java Run Configuration:
   - Run → Edit Configurations
   - Add VM options: -Xmx4g (allocate 4GB RAM)

3. Use SSD for input/output files:
   - HDD: ~1 hour per 55GB
   - SSD: ~15-25 minutes per 55GB

4. Don't use Windows file indexing on the data folder:
   - Right-click data folder → Properties
   - Uncheck "Allow files in this folder to have contents indexed"


═══════════════════════════════════════════════════════════════════════════════════
8. TROUBLESHOOTING
═══════════════════════════════════════════════════════════════════════════════════

❌ Problem: "Cannot find file: data/ol_dump_editions_2026-04-30.txt"
✅ Solution:
   1. Make sure the file exists at the path specified in Main.java
   2. Use absolute path: "C:/Users/saksh/.../data/ol_dump_editions_2026-04-30.txt"
   3. Check file name spelling (case-sensitive on Linux/Mac)

❌ Problem: "Cannot find symbol: ObjectMapper"
✅ Solution:
   1. Maven dependencies not downloaded
   2. Try: Build → Rebuild Project
   3. Or: File → Invalidate Caches → Invalidate and Restart
   4. Make sure Java 21 is selected as SDK

❌ Problem: "Out of Memory Exception"
✅ Solution:
   1. Increase heap memory: -Xmx8g (use 8GB instead of default)
   2. Run from command line instead of IDE
   3. Make sure no other heavy programs running

❌ Problem: Program runs but produces empty CSV (only header)
✅ Solution:
   1. File format might be different
   2. Check first few lines of input file manually
   3. Add debug output to see what's being skipped
   4. Verify JSON format is what we expect

❌ Problem: Very slow processing speed
✅ Solution:
   1. Input file is on slow HDD → Move to SSD
   2. Antivirus scanning files → Add to exclusion
   3. System is low on RAM → Close other programs
   4. Run from command line with optimized settings


═══════════════════════════════════════════════════════════════════════════════════
✅ NEXT STEPS
═══════════════════════════════════════════════════════════════════════════════════

1. Generate the CSV file with this program
2. Import the CSV into PostgreSQL:

   CREATE TABLE books (
       openlibrary_id VARCHAR(20) PRIMARY KEY,
       title VARCHAR(500) NOT NULL,
       author TEXT,
       publish_year YEAR,
       pages INT,
       isbn VARCHAR(20) UNIQUE
   );

   COPY books FROM 'output/books_clean.csv' CSV HEADER;

3. Now you have clean data ready for your Spring Boot backend!

