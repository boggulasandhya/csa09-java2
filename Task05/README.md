# Task 05: Correctness, Security & Transaction Safety

**Student Name:** [Student Name]  
**Register Number:** [Register Number]  
**Course Code:** CSA09 - Programming in Java  
**Java Version:** 21.0.1 LTS  

---

## 1. ACID Transaction Engineering (Part A - Task A5)

### Scenario
Transfer **₹500** from **Hostel Wallet** to **Canteen Wallet**.

### Transaction Pseudocode with Commit and Rollback
```text
ALGORITHM transferWalletFunds(sourceWalletId, destWalletId, amount):
    INPUT: sourceWalletId of type String, destWalletId of type String, amount of type Double
    OUTPUT: Boolean indicating transaction commit success

    IF amount <= 0 THEN
        THROW IllegalArgumentException("Amount must be positive")
    END IF

    connection ← DatabaseManager.getConnection()
    TRY
        connection.setAutoCommit(FALSE) // Step 1: Disable Auto-Commit to begin transaction

        // Step 2: Check balance with pessimistic lock
        sourceBalance ← QUERY_BALANCE_FOR_UPDATE(connection, sourceWalletId)
        IF sourceBalance < amount THEN
            THROW TransactionException("Insufficient wallet balance: " + sourceBalance)
        END IF

        // Step 3: Deduct ₹500 from source
        EXECUTE_UPDATE(connection, "UPDATE wallets SET balance = balance - ? WHERE wallet_id = ?", amount, sourceWalletId)

        // Step 4: Credit ₹500 to destination
        EXECUTE_UPDATE(connection, "UPDATE wallets SET balance = balance + ? WHERE wallet_id = ?", amount, destWalletId)

        // Step 5: Atomically commit all changes
        connection.commit()
        LOG "Transfer committed successfully"
        RETURN TRUE

    CATCH Exception ex THEN
        LOG_ERROR "Fatal transaction error: " + ex.message
        IF connection IS NOT NULL THEN
            connection.rollback() // Step 6: Atomic Rollback on failure
            LOG "Transaction rolled back. Wallet balances restored."
        END IF
        RETURN FALSE

    FINALLY
        IF connection IS NOT NULL THEN
            connection.setAutoCommit(TRUE) // Reset connection state
            connection.close()
        END IF
    END TRY
END ALGORITHM
```

---

## 2. Comparison: One Transaction vs. Two Independent Auto-Commit Updates

| Scenario | Single ACID Transaction (`autoCommit = false`) | Two Auto-Commit Updates (`autoCommit = true`) |
| :--- | :--- | :--- |
| **Normal Execution** | Both wallets updated; committed atomically | Both updates succeed independently |
| **Failure Halfway (e.g. crash after debit)** | `connection.rollback()` restores original balances; **Zero money created or lost** | ₹500 is debited from Hostel Wallet, but Canteen Wallet never receives it. **₹500 vanishes permanently!** |
| **Atomicity** | Guaranteed (All-or-Nothing) | **Violated** (Partial state persisted) |
| **Consistency** | Total system balance invariant ($H + C = K$) maintained | Total balance corrupted ($H + C = K - 500$) |

---

## 3. SQL Injection Analysis (Part B - Task B2)

### Unsafe Dynamic SQL String Concatenation:
```sql
SELECT * FROM user_accounts WHERE username = '' OR '1'='1' AND password_hash = 'anything'
```

### How the Attack Works
1. The attacker enters `' OR '1'='1` in the username input box.
2. The dynamic string builder directly substitutes this value into the query.
3. Because `'1'='1'` evaluates to **TRUE**, the `WHERE` clause always evaluates to TRUE regardless of password!
4. The database returns the first user record (typically administrator), completely bypassing authentication!

### How `PreparedStatement` Prevents SQL Injection
1. The database server compiles and caches the query execution plan **before** values are bound:
   ```sql
   SELECT * FROM user_accounts WHERE username = ? AND password_hash = ?
   ```
2. The payload `' OR '1'='1` is transmitted in a separate binary protocol packet as raw literal string data.
3. The SQL parser never interprets the quotes or `OR` operator as SQL language keywords. It looks for a literal username equal to the string `"' OR '1'='1"`, which does not exist, and safely denies access.

---

## 4. Adversarial Input Test Table

| Adversarial Input | Target Component | Observed Behavior | Underlying Design Vulnerability Revealed |
| :--- | :--- | :--- | :--- |
| `' OR '1'='1` | `UnsafeLoginService` | Access Granted (Bypass) | Lack of parameterized queries; mixing code and data |
| `' OR '1'='1` | `SafeLoginService` | Access Denied | Correct use of `PreparedStatement` parameter placeholders |
| `P1002,DAMAGED_LINE` | `PassStore.find()` | Skipped line; returns null | Fixed column assumptions in basic split parsers |
| `P1004,...INVALID_AMT` | `PassLoader` | Caught NumberFormatException | Lack of strict upfront regex/type validation |
| Mid-Batch Crash | `WalletService` | Atomic Rollback | Highlights fatal danger of default auto-commit |

---

## 5. How to Compile and Run
```powershell
javac Task05\src\*.java
java -cp Task05\src Task05Runner
```
