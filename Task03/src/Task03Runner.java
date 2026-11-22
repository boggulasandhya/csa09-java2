import java.util.List;

/**
 * Task03 Standalone Runner demonstrating Generic DAO operations.
 */
public class Task03Runner {

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("   TASK 03: DATA-ACCESS DESIGN PATTERN (DAO) VERIFICATION                 ");
        System.out.println("==========================================================================\n");

        Dao<Student, String> studentDao = new StudentDao();

        // 1. Insert
        Student s1 = new Student("S101", "RA2411003010001", "Aarav Sharma", "Computer Science", "aarav@simats.edu", 8.85);
        Student s2 = new Student("S102", "RA2411003010002", "Diya Patel", "Electronics", "diya@simats.edu", 9.15);

        studentDao.insert(s1);
        studentDao.insert(s2);
        System.out.println(">> 1. Inserted Students via Generic DAO:");
        System.out.println("   " + s1);
        System.out.println("   " + s2);

        // 2. Find by ID
        System.out.println("\n>> 2. FindById Test:");
        Student found = studentDao.findById("S101").orElse(null);
        System.out.println("   Retrieved Student S101: " + found);

        // 3. Update
        System.out.println("\n>> 3. Update Student CGPA to 9.20:");
        s1.setCgpa(9.20);
        studentDao.update(s1);
        System.out.println("   Updated Student S101: " + studentDao.findById("S101").orElse(null));

        // 4. Find All
        System.out.println("\n>> 4. FindAll Test:");
        List<Student> all = studentDao.findAll();
        System.out.println("   Total Students Stored: " + all.size());
        for (Student s : all) {
            System.out.println("   - " + s);
        }

        // 5. Delete
        System.out.println("\n>> 5. Delete Student S102:");
        boolean deleted = studentDao.delete("S102");
        System.out.println("   Deletion status: " + deleted);
        System.out.println("   Remaining Students: " + studentDao.findAll().size());

        System.out.println("\n>>> TASK 03 VERIFICATION COMPLETED SUCCESSFULLY <<<");
    }
}
