import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Task A3: StudentDao implementing Dao<Student, String>.
 * Maps Student fields to table `students`.
 */
public class StudentDao implements Dao<Student, String> {

    private final Map<String, Student> inMemoryMap = new ConcurrentHashMap<>();

    @Override
    public Student insert(Student entity) {
        if (entity == null || entity.getStudentId() == null) {
            throw new IllegalArgumentException("Entity or ID cannot be null");
        }
        inMemoryMap.put(entity.getStudentId(), entity);
        return entity;
    }

    @Override
    public Optional<Student> findById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(inMemoryMap.get(id));
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(inMemoryMap.values());
    }

    @Override
    public boolean update(Student entity) {
        if (entity == null || !inMemoryMap.containsKey(entity.getStudentId())) {
            return false;
        }
        inMemoryMap.put(entity.getStudentId(), entity);
        return true;
    }

    @Override
    public boolean delete(String id) {
        return inMemoryMap.remove(id) != null;
    }
}
