╔════════════════════════════════════════════════════════════════════════════���═══╗
║                         EXAMPLE DATA & SAMPLES                              ║
├────────────────────────────────────────────────────────────────────────────────┤
║                    Input File Format vs Output Format                        ║
╚═════════════════════════════════════���══════════════════════════════════════════╝


═══════════════════════════════════════════════════════════════════════════════════
EXAMPLE 1: A Simple Book Record
═══════════════════���═══════════════════════════════════════════════════════════════

INPUT (ONE LINE from ol_dump_editions_2026-04-30.txt):
----
/type/edition	/books/OL1M	1	2020-01-01T12:00:00	{"key": "/books/OL1M", "title": "The Great Gatsby", "authors": [{"key": "/authors/OL45883A"}], "publish_date": "1925", "number_of_pages": 180, "isbn_13": ["9780743273565"], "isbn_10": ["0743273567"]}

PROCESSING:
1. Split by TAB → 5 columns
2. Extract JSON from last column
3. Parse JSON to get:
   - key: "/books/OL1M" → extract ID "OL1M"
   - title: "The Great Gatsby"
   - authors: [{"key": "/authors/OL45883A"}] → extract "OL45883A"
   - publish_date: "1925" → extract year "1925"
   - number_of_pages: 180
   - isbn_13: ["9780743273565"] → use this "9780743273565"
4. Validate: Has title? YES. Has ISBN? YES → WRITE TO CSV

OUTPUT (ONE ROW in books_clean.csv):
----
OL1M,The Great Gatsby,OL45883A,1925,180,9780743273565


═══════════════════════════════════════════════════════════════════════════════════
EXAMPLE 2: Book with Multiple Authors
═══════════════════════════════════════════════════════════════════════════════════

INPUT:
----
/type/edition	/books/OL484656M	1	2020-01-01	{"key": "/books/OL484656M", "title": "Harry Potter and the Sorcerer's Stone", "authors": [{"key": "/authors/OL23919A"}, {"key": "/authors/OL3087A"}], "publish_date": "June 26, 1997", "number_of_pages": 309, "isbn_13": ["9780439708180"]}

PROCESSING:
1. Extract authors array: [{"key": "/authors/OL23919A"}, {"key": "/authors/OL3087A"}]
2. Extract IDs: "OL23919A", "OL3087A"
3. Join with "|": "OL23919A|OL3087A"
4. Extract year from "June 26, 1997" → "1997"

OUTPUT:
----
OL484656M,Harry Potter and the Sorcerer's Stone,OL23919A|OL3087A,1997,309,9780439708180


═══════════════════════════════════════════════════════════════════════════════════
EXAMPLE 3: Book with Title Containing Comma (CSV Escaping)
═══════════════════════════════════════════════════════════════════════════════════

INPUT:
----
/type/edition	/books/OL50M	1	2020-01-01	{"key": "/books/OL50M", "title": "C++, the Good Parts", "publish_date": "2015", "isbn_10": ["0596517742"]}

PROCESSING:
1. title: "C++, the Good Parts" (contains comma!)
2. When writing CSV, wrap in quotes: "C++, the Good Parts"

OUTPUT:
----
OL50M,"C++, the Good Parts",,2015,,0596517742

Note: author and pages are empty, so we just have commas without values


═════════════════════════════════════════════════════════════════════════��═════════
EXAMPLE 4: Record SKIPPED - Missing Title
══════════════════════════════════════════════════════════════════��════════════════

INPUT:
----
/type/edition	/books/OL100M	1	2020-01-01	{"key": "/books/OL100M", "authors": [{"key": "/authors/OL1A"}], "isbn_13": ["123456789"]}

PROCESSING:
1. Has key? YES
2. Has title? NO ✗
3. Has ISBN? YES
4. Validation: title is empty → SKIP THIS RECORD

STATISTICS: This record is counted as "skipped" (missing title)


═══════════════════════════════════════════════════════════════════════════════════
EXAMPLE 5: Record SKIPPED - Missing ISBN
═══════════════════════════════════════════════════════════════════════════════════

INPUT:
----
/type/edition	/books/OL200M	1	2020-01-01	{"key": "/books/OL200M", "title": "Unknown Book", "authors": [{"key": "/authors/OL2A"}], "publish_date": "2000"}

PROCESSING:
1. Has title? YES
2. Has isbn_13? NO
3. Has isbn_10? NO ✗
4. Validation: both ISBNs are missing → SKIP THIS RECORD

STATISTICS: This record is counted as "skipped" (missing ISBN)


═══════════════════════════════════════════════════════════════════════════════════
EXAMPLE 6: Record SKIPPED - Bad JSON
═══════════════════════════════════════════════════════════════════════════════════

INPUT:
----
/type/edition	/books/OL300M	1	2020-01-01	{invalid json content}

PROCESSING:
1. Try to parse JSON: {"invalid json content"}
2. Exception caught: "Unexpected character 'i'" (invalid JSON)
3. Skip this record and continue

STATISTICS: This record is counted as error and skipped


═══════════════════════════════════════════════════════════════════════════════════
EXPECTED CSV OUTPUT (First 10 rows)
═══════════════════════════════════════════════════════════════════════════════════

openlibrary_id,title,author,publish_year,pages,isbn
OL1M,The Great Gatsby,OL45883A,1925,180,9780743273565
OL2M,1984,OL123A,1949,328,9780451524935
OL3M,To Kill a Mockingbird,OL456A,1960,336,9780061120084
OL4M,Pride and Prejudice,OL789A,1813,279,9780141439518
OL5M,"Harry Potter and the Sorcerer's Stone",OL234A|OL567A,1997,309,9780439708180
OL6M,The Catcher in the Rye,OL890A,1951,301,9780316769174
OL7M,The Lord of the Rings,OL012A,1954,1168,9780544003415
OL8M,The Hobbit,OL345A,1937,310,9780547928227
OL9M,Brave New World,OL678A,1932,288,9780060085345
OL10M,Fahrenheit 451,OL901A,1953,227,9780451524934


═══════════════════════════════════════════════════════════════════════════════════
FULL EXAMPLE: Tracing One Record Through the Program
═══════════════════════════════════════════════════════════════════════════════════

LINE 42,571 in input file:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
/type/edition	/books/OL42571M	42571	2023-05-15T14:32:00	{"key":"/books/OL42571M","title":"Clean Code","authors":[{"key":"/authors/OL5678A"}],"publish_date":"August 1, 2008","number_of_pages":464,"isbn_13":["9780132350884"],"isbn_10":["0132350882"],"publisher":"Prentice Hall"}

STEP-BY-STEP PROCESSING:
━━━━━━━━━━━━━━━━━━━━━━━━
1. Read line ✓
2. Split by TAB (5 columns) ✓
3. Extract JSON: {"key":"/books/OL42571M",...} ✓
4. Parse with ObjectMapper ✓
5. Extract fields:
   ├─ key: "/books/OL42571M" → "OL42571M" ✓
   ├─ title: "Clean Code" ✓
   ├─ authors: [{"key":"/authors/OL5678A"}] → "OL5678A" ✓
   ├─ publish_date: "August 1, 2008" → year "2008" ✓
   ├─ number_of_pages: 464 ✓
   ├─ isbn_13: ["9780132350884"] → "9780132350884" ✓
   └─ isbn_10: ["0132350882"] (has isbn_13, so skip this)
6. Validate:
   ├─ Title exists? YES ✓
   └─ ISBN exists? YES ✓
7. Write to CSV:
   OL42571M,Clean Code,OL5678A,2008,464,9780132350884

RESULT: ✅ Record successfully processed and written to CSV


═══════════════════════════════════════════════════════════════════════════════════
FILE SIZE EXPECTATIONS
═══════════════════════════════════════════════════════════════════════════════════

Input:   55 GB  (ol_dump_editions_2026-04-30.txt)
Output:  2-3 GB (books_clean.csv)

Ratio: About 35M-40M lines → 8M-10M valid records
(This means ~70-75% of records are skipped due to missing title or ISBN)

Processing Time:
- On SSD: 15-25 minutes
- On HDD: 45 minutes - 2 hours
- Depends on CPU speed and available RAM

