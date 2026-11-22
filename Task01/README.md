# Task 01: Bus Pass File Store (Delimited & Binary Persistence)

**Student Name:** [Student Name]  
**Register Number:** [Register Number]  
**Course Code:** CSA09 - Programming in Java  
**Java Version:** 21.0.1 LTS  

---

## 1. Task Overview & Theoretical Design (Part A - Task A1)

### Scenario
The University Transport Office maintains ~8,000 bus-pass records each year. Each record contains:
- `passId` (e.g., `P1001`)
- `registerNumber` (e.g., `RA2411003010001`)
- `studentName` (e.g., `Aarav Sharma`)
- `routeNumber` (e.g., `104`)
- `boardingStop` (e.g., `Tambaram`)
- `validityDate` (e.g., `2026-12-31`)
- `amountPaid` (e.g., `18500.00`)

### Record Layouts
1. **Delimited Text File Layout (`CSV / Comma-Separated`):**
   ```text
   passId,registerNumber,studentName,routeNumber,boardingStop,validityDate,amountPaid\n
   P1001,RA2411003010001,Aarav Sharma,104,Tambaram,2026-12-31,18500.00
   ```
   *Storage overhead:* Variable-length lines separated by newline (`\n`). ASCII / UTF-8 encoded text.

2. **Binary File Layout (`DataOutputStream`):**
   ```text
   [writeUTF(passId)] [writeUTF(registerNumber)] [writeUTF(studentName)] 
   [writeInt(routeNumber: 4 bytes)] [writeUTF(boardingStop)] 
   [writeLong(epochDay: 8 bytes)] [writeDouble(amountPaid: 8 bytes)]
   ```
   *Storage overhead:* Compact raw binary format with 2-byte UTF length prefixes and machine-format numbers.

3. **Fixed-Length Binary Layout (`RandomAccessFile`):**
   - Total fixed size: **128 bytes** per record
   - `passId`: 10 bytes ASCII
   - `registerNumber`: 16 bytes ASCII
   - `studentName`: 32 bytes ASCII
   - `routeNumber`: 4 bytes int (big-endian)
   - `boardingStop`: 24 bytes ASCII
   - `validityDate`: 8 bytes long (epoch day)
   - `amountPaid`: 8 bytes double
   - Reserved padding: 26 bytes

---

## 2. Pseudocode (SIMATS Algorithmic Standard)

### Operation 1: Add a Pass (`addPass`)
```text
ALGORITHM addPass(pass, filePath):
    INPUT: pass of type BusPass, filePath of type String
    OUTPUT: Boolean indicating success

    IF pass IS NULL OR NOT isValid(pass) THEN
        THROW ValidationException("Invalid pass record")
    END IF

    TRY
        OPEN file at filePath in APPEND mode WITH UTF-8 writer
        serializedRecord ← FORMAT("%s,%s,%s,%d,%s,%s,%.2f",
            pass.id, pass.regNo, pass.name, pass.route, pass.stop, pass.date, pass.amount)
        WRITE serializedRecord TO file
        WRITE NEWLINE TO file
        FLUSH file buffer to OS
        CLOSE file
        RETURN TRUE
    CATCH IOException ex THEN
        LOG "Append failed: " + ex.message
        RETURN FALSE
    END TRY
END ALGORITHM
```

### Operation 2: Find a Pass by ID (`findPassById`) - Resilient to Damaged Lines
```text
ALGORITHM findPassById(searchId, filePath):
    INPUT: searchId of type String, filePath of type String
    OUTPUT: BusPass object or NULL

    IF NOT FILE_EXISTS(filePath) OR searchId IS EMPTY THEN
        RETURN NULL
    END IF

    TRY
        OPEN file at filePath WITH BufferedReader
        WHILE (line ← READ_LINE(file)) IS NOT NULL DO
            IF TRIM(line) IS EMPTY THEN
                CONTINUE
            END IF
            fields ← SPLIT(line, ",")
            IF LENGTH(fields) < 1 THEN
                CONTINUE
            END IF
            IF fields[0] EQUALS_IGNORE_CASE(searchId) THEN
                TRY
                    pass ← PARSE_BUS_PASS(line)
                    CLOSE file
                    RETURN pass
                CATCH ParsingException ex THEN
                    LOG_WARNING "Requested record is damaged. Returning NULL."
                    CLOSE file
                    RETURN NULL
                END TRY
            END IF
            // Damaged non-matching lines are silently skipped to preserve forward scanning
        END WHILE
        CLOSE file
        RETURN NULL
    CATCH IOException ex THEN
        THROW PersistenceException("File read error", ex)
    END TRY
END ALGORITHM
```

### Operation 3: List Passes on a Route (`listPassesByRoute`)
```text
ALGORITHM listPassesByRoute(targetRoute, filePath):
    INPUT: targetRoute of type Integer, filePath of type String
    OUTPUT: List of BusPass records

    passesList ← EMPTY_LIST()
    IF NOT FILE_EXISTS(filePath) THEN
        RETURN passesList
    END IF

    TRY
        OPEN file at filePath WITH BufferedReader
        WHILE (line ← READ_LINE(file)) IS NOT NULL DO
            IF TRIM(line) IS EMPTY THEN
                CONTINUE
            END IF
            TRY
                pass ← PARSE_BUS_PASS(line)
                IF pass.routeNumber EQUALS targetRoute THEN
                    passesList.APPEND(pass)
                END IF
            CATCH ParsingException ex THEN
                // Skip damaged line and proceed with next line
                CONTINUE
            END TRY
        END WHILE
        CLOSE file
        RETURN passesList
    CATCH IOException ex THEN
        THROW PersistenceException("Route scan error", ex)
    END TRY
END ALGORITHM
```

---

## 3. Damaged Data & Failure Handling Strategy

1. **Damaged Line (Wrong Field Count or Corrupted Types):**
   - The scanner isolates parsing inside an inner `try-catch` block per line.
   - If a line has fewer than 7 fields or non-numeric amounts, it logs a warning with line number, skips to the next newline boundary, and continues scanning without terminating.
2. **Missing File:**
   - Validated upfront via `File.exists()`. If missing during write, parent directories and file are created on demand. During read, returns safe empty lists or `null` instead of unhandled exceptions.
3. **Incomplete Write After Power Failure:**
   - Mitigated using atomic temp-file replace pattern: records are written and flushed to `bus_passes.txt.tmp`, followed by an atomic filesystem rename `Files.move(temp, target, ATOMIC_MOVE, REPLACE_EXISTING)`.

---

## 4. Architectural Comparison: Delimited Text vs. RandomAccessFile Fixed-Length

| Evaluation Metric | Delimited Text File (`CSV`) | Fixed-Length `RandomAccessFile` |
| :--- | :--- | :--- |
| **Search Time Complexity** | $O(N)$ sequential full scan | $O(1)$ direct indexed seek `raf.seek(pos)` |
| **Record Size** | Variable (compact, ~60–80 bytes) | Fixed (128 bytes, padded) |
| **Storage Efficiency** | High (no internal fragmentation) | Lower (~30% padding overhead) |
| **Human Readability** | Yes (plain text, editable in Notepad) | No (binary format, hex editor needed) |
| **In-Place Updates** | Impossible without rewriting whole file | $O(1)$ in-place record overwrite |
| **Corruption Resilience** | Line delimiter synchronization | Byte offset alignment boundary |

---

## 5. Compile and Execution Instructions

### Direct Compilation:
```powershell
javac Task01\src\*.java
java -cp Task01\src Task01Runner
```

### Expected Output:
```text
>> Step 1: Testing Resilient Search on Dataset with Corrupted Line P1002:
Expected output for P1003: record found.
Actual output   for P1003: BusPass[ID=P1003, RegNo=RA2411003010003, Name='Kavya Sundaram', Route=104, Stop='Chromepet', ValidUntil=2026-12-31, Amount=₹17000.00]

Expected output for P1002: null for damaged line.
Actual output   for P1002: null (Handled Gracefully)
```
