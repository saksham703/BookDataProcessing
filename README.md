# Open Library Data Processor

Convert 55GB Open Library data dump into clean CSV for PostgreSQL import.

## Documentation

Choose based on your needs:

1. **[QUICK_START.md](QUICK_START.md)** ⚡ - **Start here!**
   - 5-minute quick setup
   - For impatient people
   - Step-by-step walk-through

2. **[SETUP_GUIDE.md](SETUP_GUIDE.md)** 📚 - Comprehensive guide
   - Detailed explanations
   - Dependencies setup
   - IntelliJ configuration
   - Troubleshooting section
   - For beginners

3. **[EXAMPLES.md](EXAMPLES.md)** 📊 - Data format reference
   - Examples of input/output
   - How records are transformed
   - CSV escaping rules
   - File size expectations


## What This Program Does

```
55GB Raw JSON Data → Memory-efficient processor → 2-3GB Clean CSV
```

### Features
✅ Processes huge files line-by-line (memory efficient)  
✅ Extracts: OpenLibrary ID, Title, Authors, Year, Pages, ISBN  
✅ Validates data (skips incomplete records)  
✅ Graceful error handling  
✅ Progress reporting (every 100k records)  
✅ Uses Jackson for JSON parsing  
✅ BufferedReader/Writer with 1MB buffers  


## Requirements

- **Java 21** or higher
- **Maven 3.6+**
- **55GB+ disk space** (20GB download + 55GB extracted)
- **4GB+ RAM** (program uses only ~1MB at a time)


## Quick Setup

1. **Prepare data file:**
   - Download: https://openlibrary.org/developers/dumps
   - Extract: `ol_dump_editions_2026-04-30.txt` (~55GB)
   - Place in: `data/ol_dump_editions_2026-04-30.txt`

2. **Run in IntelliJ:**
   - Open `src/Main.java`
   - Click green play button (▶) or press `Shift+F10`
   - Wait for completion

3. **Get output:**
   - File: `output/books_clean.csv` (2-3GB)
   - Ready to import to PostgreSQL


## Project Structure

```
BookDataProcessing/
├── pom.xml                        ← Maven dependencies (Jackson)
├── src/
│   ├── Main.java                  ← Entry point
│   └── OpenLibraryDataProcessor.java ← Processing logic
├── data/                          ← Your input file here
│   └── ol_dump_editions_2026-04-30.txt
├── output/                        ← Generated CSV
│   └── books_clean.csv
├── QUICK_START.md                 ← Start here!
├── SETUP_GUIDE.md                 ← Detailed guide
└── EXAMPLES.md                    ← Data examples
```


## Processing Time

| Storage | Time | Speed |
|---------|------|-------|
| SSD | 15-30 min | 30k+ lines/sec |
| HDD | 45 min - 2 hrs | 5-15k lines/sec |


## Output Format

**CSV Columns:**
```
openlibrary_id,title,author,publish_year,pages,isbn
```

**Example Rows:**
```
OL1M,The Great Gatsby,OL45883A,1925,180,9780743273565
OL2M,1984,OL123A,1949,328,9780451524935
OL3M,Harry Potter and the Sorcerer's Stone,OL234A|OL567A,1997,309,9780439708180
```


## Validation Rules

Records are **skipped** if:
- ❌ Title is empty
- ❌ Both ISBN-13 AND ISBN-10 are missing

**~70% of records are typically skipped** due to missing data.


## Dependencies

Jackson for JSON parsing (automatically downloaded by Maven):
- `jackson-databind`
- `jackson-annotations`
- `jackson-core`


## Next Steps

1. Run this program → get `books_clean.csv`
2. Import to PostgreSQL:
   ```sql
   COPY books FROM '/path/to/books_clean.csv' CSV HEADER;
   ```
3. Use data in your Spring Boot backend


## Troubleshooting

See [SETUP_GUIDE.md](SETUP_GUIDE.md#troubleshooting) for:
- Cannot find file
- Missing Jackson dependencies
- Out of memory errors
- Slow processing
- Empty output


## How It Works

1. **Read** - Line-by-line with 1MB buffered reading
2. **Parse** - Extract JSON from last column
3. **Extract** - Get title, authors, ISBN, year, etc.
4. **Validate** - Skip if missing title or ISBN
5. **Write** - Append to CSV file with proper escaping
6. **Progress** - Report every 100k  records


## Performance Tips

- Run on **SSD** instead of HDD (5x faster)
- Close heavy apps (Chrome, etc.)
- Allocate more RAM: `-Xmx8g` VM option
- Disable antivirus scanning for data folder


## Code Structure

**Main.java**
```java
- Entry point
- Configure input/output paths
- Create processor and run
```

**OpenLibraryDataProcessor.java**
```java
- process() - Main loop
- processLine() - Handle each line
- extract() - Get book data from JSON
- validate() - Check if record is complete
- writeRecord() - Write to CSV
```


## Questions?

1. **For quick setup** → Read [QUICK_START.md](QUICK_START.md)
2. **For detailed explanations** → Read [SETUP_GUIDE.md](SETUP_GUIDE.md)
3. **For data examples** → Read [EXAMPLES.md](EXAMPLES.md)
4. **For troubleshooting** → See SETUP_GUIDE.md#troubleshooting


---

**Project:** Open Library Data Processing  
**Language:** Java 21  
**Framework:** Maven  
**Purpose:** ETL pipeline for book data  
**Next Step:** PostgreSQL + Spring Boot

