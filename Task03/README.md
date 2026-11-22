# Task 03: Data-Access Object (DAO) Design Pattern

**Student Name:** [Student Name]  
**Register Number:** [Register Number]  
**Course Code:** CSA09 - Programming in Java  
**Java Version:** 21.0.1 LTS  

---

## 1. Analysis of Repeated JDBC Operations (Part A - Task A3)

### Scenario
In legacy systems, classes like `StudentDB`, `CourseDB`, and `MarksDB` each write repetitive JDBC boilerplates.

### Common Steps vs. Parts that Differ
| Pipeline Phase | Common In All DB Classes | Parts That Differ In Each Class |
| :--- | :--- | :--- |
| **Connection & Session** | Obtaining `Connection`, `setAutoCommit`, error handling, closing resources | Database table names, schema constraints |
| **SQL Formulation** | Executing SQL (`INSERT`, `SELECT`, `UPDATE`, `DELETE`) | Specific SQL queries, columns, foreign keys |
| **Parameter Binding** | Setting parameter indexes (`ps.set...()`) | Column data types, entity attribute getters |
| **Result Mapping** | Traversing `ResultSet` cursor (`rs.next()`) | Object construction, column-to-field mapping |

---

## 2. Generic `Dao<T, K>` Interface Design
```java
public interface Dao<T, K> {
    T insert(T entity);
    Optional<T> findById(K id);
    List<T> findAll();
    boolean update(T entity);
    boolean delete(K id);
}
```

---

## 3. Object-to-Table Mapping for `Student`

| Student Object Field | Student Table Column | SQL Data Type | Primary Key? |
| :--- | :--- | :--- | :--- |
| `studentId` | `student_id` | `VARCHAR(32)` | **PRIMARY KEY** |
| `registerNumber` | `register_number` | `VARCHAR(32)` | `UNIQUE` |
| `fullName` | `full_name` | `VARCHAR(100)` | No |
| `department` | `department` | `VARCHAR(50)` | No |
| `email` | `email` | `VARCHAR(100)` | `UNIQUE` |
| `cgpa` | `cgpa` | `DECIMAL(4,2)` | No |

---

## 4. Architectural Comparison: Generic DAO vs. Direct SQL in Service / GUI

| Evaluation Criteria | Generic DAO Architecture | SQL Embedded in GUI / Service |
| :--- | :--- | :--- |
| **Separation of Concerns (SoC)** | Strict separation of UI, business logic, and persistence layers | Violates SoC (spaghetti code mixing UI and SQL) |
| **Unit Testability & Mocking** | Trivial to mock (`Dao<T, K>` interface mocked in tests) | Extremely difficult (requires live database to test UI) |
| **Maintainability** | Schema modifications isolated to a single DAO class | Schema changes require searching across hundreds of UI files |
| **SQL Injection Risk** | Centralized parameterization in prepared statements | High likelihood of unsafe string concatenation |
| **Reusability** | Methods reused across multiple services and controllers | Duplicate SQL queries repeated across multiple screens |

---

## 5. How to Compile and Run
```powershell
javac Task03\src\*.java
java -cp Task03\src Task03Runner
```
