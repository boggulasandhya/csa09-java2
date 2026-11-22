# Task 04: Java Object Serialization & Transient Field Engineering

**Student Name:** [Student Name]  
**Register Number:** [Register Number]  
**Course Code:** CSA09 - Programming in Java  
**Java Version:** 21.0.1 LTS  

---

## 1. Domain Object Graph & Transient Analysis (Part A - Task A4)

### Domain Object Hierarchy
```text
Hostel (Root Aggregate)
  └── List<Room>
        └── List<Resident>
              ├── name (String)
              ├── registerNumber (String)
              ├── roomNumber (int)
              ├── password (transient String)
              └── liveConnection (transient java.sql.Connection)
```

### 1. Transient Field Decisions & Justifications
- **`password` (Sensitive User Credential):**
  - *Reason:* If `password` were serialized, plain-text or reversibly hashed user credentials would be written directly to files or transmitted across unencrypted networks. Anyone with file system access could read student credentials. Marking it `transient` prevents security leakage.
- **`liveConnection` (`java.sql.Connection`):**
  - *Reason:* A JDBC `Connection` represents an active operating system socket descriptor and stateful database protocol session tied to a specific client port and server PID. OS network handles cannot survive JVM shutdown, serialization to disk, or network transfer across hosts. Attempting to serialize a non-transient `Connection` also throws `java.io.NotSerializableException`.

### 2. Complete Object Graph Traversal
When `oos.writeObject(hostel)` is invoked:
1. Java reflection inspects `Hostel` and writes its header, class metadata, and fields (`hostelName`, `campusLocation`).
2. It encounters the `rooms` list and recursively visits each `Room` in the collection.
3. For each `Room`, it serializes `roomNumber`, `floor`, and recursively traverses the `residents` collection.
4. For each `Resident`, it writes persistent fields (`name`, `registerNumber`, `roomNumber`). Transient fields (`password`, `liveConnection`) are skipped.
5. All references, cyclic dependencies, and object identities are preserved using an internal object handle table.

### 3. Schema Evolution: Adding a New Field (`emergencyContact`)
- If a new field (`private String emergencyContact;`) is added after older files have been serialized:
  - If `serialVersionUID` is **explicitly matched** (e.g. `301L`), Java deserialization gracefully initializes the newly added field to its default value (`null` or custom default set in `readObject()`), maintaining **backward compatibility**.
  - If `serialVersionUID` was omitted, the Java runtime auto-generates a hash from the class signature. Adding a field changes the hash, causing deserialization to throw a fatal `java.io.InvalidClassException: local class incompatible`!

### 4. Architectural Comparison: Java Serialization vs. CSV vs. JSON

| Feature | Standard Java Serialization | CSV (Delimited Text) | JSON (`Jackson / Gson`) |
| :--- | :--- | :--- | :--- |
| **Language Interoperability** | Java-only (Proprietary protocol) | Universal (any language) | Universal (web standard) |
| **Human Readability** | Binary only (Unreadable) | High (Plain text, tables) | High (Key-value text) |
| **Schema Evolution** | Fragile (Relies on `serialVersionUID`) | Rigid (Column order sensitive) | Highly flexible (Optional keys) |
| **Cyclic Graph Support** | Native out-of-the-box | None | Requires custom resolver |
| **Security Risks** | High (Vulnerable to gadget chain RCE) | Very Low (Plain data parsing) | Low (Safe parsers) |

---

## 2. How to Compile and Run
```powershell
javac Task04\src\*.java
java -cp Task04\src Task04Runner
```
