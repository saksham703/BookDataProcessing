╔════════════════════════════════════════════════════════════════════════════════╗
║                           QUICK START GUIDE (5 Minutes)                      ║
├────────────────────────────────────────────────────────────────────────────────┤
║         Get the program running in 5 minutes from complete scratch              ║
╚════════════════════════════════════════════════════════════════════════════════╝


🚀 QUICK START (For Impatient People)
═════════════════════════════════════════════════════════════════════════════════

⏱️  STEP 1: Verify Java Installation (1 minute)
──────────────────────────────────────────────
1. Open PowerShell (Windows) or Terminal (Mac/Linux)
2. Run: java -version
3. You should see: openjdk version "21" or higher

✅ Already have Java 21? Skip to STEP 3

❌ Don't have Java 21?
   Download: https://www.oracle.com/java/technologies/downloads/
   Install the Java 21 JDK
   Then restart your PowerShell/Terminal


⏱️  STEP 2: Get the Data File (This is the longest part!)
──────────────────────────────────────────────────
1. Download: https://openlibrary.org/developers/dumps
   Look for: ol_dump_editions_2026-04-30.txt.gz (~20GB download)
2. Extract with 7-Zip or built-in tools
   → This creates ol_dump_editions_2026-04-30.txt (~55GB)
3. Move file to your project:
   C:\Users\saksh\IdeaProjects\BookDataProcessing\data\
   (Create the "data" folder if it doesn't exist)

💾 Total disk space needed: ~75GB (20GB .gz + 55GB extracted)


⏱️  STEP 3: Open Project in IntelliJ (2 minutes)
───────────────────────────────────────────────
1. Open IntelliJ IDEA
2. File → Open
3. Select: C:\Users\saksh\IdeaProjects\BookDataProcessing
4. Wait for IntelliJ to index files
5. Press Ctrl+Shift+F9 to rebuild project (downloads dependencies)
   → Wait for "Build SUCCESS" message


⏱️  STEP 4: Run the Program (2 minutes - or many hours if processing large file)
─────────────────────────────────────────────────────────────────────────
1. Open src/Main.java
2. Click the green play button (▶) next to "public static void main"
   OR press Shift+F10
3. Program starts in built-in terminal
4. You see progress every 100,000 lines
5. Wait for "Processing Complete!" message


📊 RESULT
─────────
✅ Output file created: C:\Users\saksh\IdeaProjects\BookDataProcessing\output\books_clean.csv

Import to PostgreSQL:
```sql
COPY books FROM 'C:\...\output\books_clean.csv' CSV HEADER;
```

🎉 Done!


═════════════════════════════════════════════════════════════════════════════════

🔍 HOW TO CHECK IF IT'S WORKING
═════════════════════════════════════════════════════════════════════════════════

You should see in the console:

  Starting Open Library Data Processing...
  Input:  data/ol_dump_editions_2026-04-30.txt
  Output: output/books_clean.csv
  ────────────────────────────────────────────────────
  Progress: 100,000 lines | 25,345 written | 74,655 skipped
  Progress: 200,000 lines | 50,231 written | 149,769 skipped
  Progress: 300,000 lines | 75,123 written | 224,877 skipped


═════════════════════════════════════════════════════════════════════════════════

❓ COMMON QUESTIONS
════════════════════════════════════════════════════════════════════════════���════

Q: How long does it take to process 55GB?
A: 15-30 minutes on SSD, 1-2 hours on HDD (depends on your computer)

Q: Will my computer crash from processing 55GB?
A: NO! The program only reads 1MB at a time into memory, not the entire file.
   Your 16GB RAM can easily handle it.

Q: How big will the output CSV be?
A: About 2-3 GB. (Most records are skipped due to missing title or ISBN)

Q: What does "skipped" mean?
A: Record was missing either:
   - Title
   - ISBN-13 AND ISBN-10
   These records are not written to CSV because they're incomplete.

Q: Can I run the program while other programs are open?
A: Yes, but it will be slower. Close memory-heavy apps (Chrome, etc.) for faster processing.

Q: What if I want to process a different file?
A: Edit Main.java:
   String inputFilePath = "data/my_different_file.txt";
   String outputCSVPath = "output/my_output.csv";

Q: The program stops and shows an error - what do I do?
A: See SETUP_GUIDE.md section "TROUBLESHOOTING"


═════════════════════════════════════════════════════════════════════════════════

📁 FOLDER STRUCTURE YOU SHOULD HAVE
═════════════════════════════════════════════════════════════════════════════════

C:\Users\saksh\IdeaProjects\BookDataProcessing\
├── pom.xml                              ← Maven config (dependencies)
├── BookDataProcessing.iml               ← IntelliJ config
├── QUICK_START.md                       ← This file
├── SETUP_GUIDE.md                       ← Detailed guide
├── EXAMPLES.md                          ← Examples
├── .git/                                ← Git repository (if using version control)
├── .idea/                               ← IntelliJ cache
├── src/
│   ├── Main.java                        ← Entry point
│   └── OpenLibraryDataProcessor.java    ← Processing logic
├── data/                                ← CREATE THIS FOLDER
│   └── ol_dump_editions_2026-04-30.txt  ← Put your 55GB file here
├── output/                              ← Auto-created
│   └── books_clean.csv                  ← Generated output file
└── target/                              ← Built files (auto-generated)


════════════════════════════════════════���════════════════════════════════════════

✅ WHAT THE PROGRAM DOES (In Plain English)
══════════════════════════════════���═════════════════════════════════════════════

1. Opens the huge 55GB file from Open Library
2. Reads it line by line (one line at a time)
3. For each line:
   ���─ Splits by TAB character
   ├─ Extracts the JSON part
   ├─ Reads JSON to get: title, authors, ISBN, page count, year
   ���─ Checks if record is valid (has title AND ISBN)
   └─ If valid → Writes to CSV file
4. Skips broken records and continues
5. Prints progress every 100,000 lines
6. When done, shows statistics:
   - Total lines processed
   - Valid records written
   - Records skipped (why)
   - Time taken
   - Processing speed (lines/sec)


═════════════════════════════════════════════════════════════════════════════════

🎓 BEGINNER-FRIENDLY EXPLANATION
═════════════════════════════════════════════════════════════════════════════════

What is Open Library?
→ Free online library with millions of books (openlibrary.org)

What is this data dump?
→ A file containing all book records in a structured format

Why is it so big (55GB)?
→ Because it contains about 35-40 MILLION book records!

What is JSON?
→ A format for storing structured data:
  {"title":"Book Name","author":"Author Name","isbn":"123456789"}

What is CSV?
→ Simple format for spreadsheet programs (Excel, Google Sheets):
  title,author,isbn
  Book Name,Author Name,123456789

Why do we need this program?
→ Convert raw JSON data → clean CSV → import to database (PostgreSQL)


═══════════════��═════════════════════════════════════════════════════════════════

⚡ PERFORMANCE TIPS
═════════════════════════════════════════════════════════════════════════════════

🐢 Slow Performance? Try these:

1. Move files to SSD (if on HDD)
   HDD: 1-2 hours
   SSD: 15-30 minutes

2. Try running from command line instead of IDE:
   ```
   mvn clean package
   mvn exec:java -Dexec.mainClass=Main
   ```

3. Close other programs (Chrome, browsers, etc.)

4. Allocate more RAM:
   Run → Edit Configurations
   Add VM options: -Xmx8g


═════════════════════════════════════════════════════════════════════════════════

📞 NEED HELP?
═════════════════════════════════════════════════════════════════════════════════

1. Read SETUP_GUIDE.md (comprehensive with troubleshooting)
2. Read EXAMPLES.md (show actual data examples)
3. Check the error message in console
4. Make sure:
   ✓ Java 21 is installed
   ✓ Data file is in correct location
   ✓ IntelliJ can find the file (rebuild project)
   ✓ You have enough disk space (~75GB)


═════════════════════════════════════════════════════════════════════════════════

🎉 THAT'S IT! YOU'RE READY TO GO!

Next time you run this program:
→ Just open Main.java
→ Press Shift+F10
→ Wait for it to finish
→ Get your clean CSV file!

