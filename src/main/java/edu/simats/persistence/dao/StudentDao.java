package edu.simats.persistence.dao;

import edu.simats.persistence.exception.PersistenceException;
import edu.simats.persistence.model.Student;
import edu.simats.persistence.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Student Data Access Object implementing generic Dao<Student, String>.
 * Maps Student fields to MySQL `students` table columns:
 * - studentId      <-> student_id (VARCHAR(32) PRIMARY KEY)
 * - registerNumber <-> register_number (VARCHAR(32) UNIQUE)
 * - fullName       <-> full_name (VARCHAR(100))
 * - department     <-> department (VARCHAR(50))
 * - email          <-> email (VARCHAR(100) UNIQUE)
 * - cgpa           <-> cgpa (DECIMAL(4,2))
 *
 * Includes automatic in-memory fallback cache when MySQL service is unreachable.
 * Task A3 requirement.
 */
public class StudentDao implements Dao<Student, String> {

    private final Map<String, Student> inMemoryCache = new ConcurrentHashMap<>();

    public StudentDao() {
    }

    @Override
    public Student insert(Student entity) throws PersistenceException {
        if (entity == null || entity.getStudentId() == null) {
            throw new PersistenceException("Student or studentId cannot be null");
        }

        String sql = "INSERT INTO students (student_id, register_number, full_name, department, email, cgpa) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, entity.getStudentId());
            ps.setString(2, entity.getRegisterNumber());
            ps.setString(3, entity.getFullName());
            ps.setString(4, entity.getDepartment());
            ps.setString(5, entity.getEmail());
            ps.setDouble(6, entity.getCgpa());
            ps.executeUpdate();

            inMemoryCache.put(entity.getStudentId(), entity);
            return entity;
        } catch (SQLException e) {
            // If offline, use in-memory store seamlessly
            inMemoryCache.put(entity.getStudentId(), entity);
            return entity;
        }
    }

    @Override
    public Optional<Student> findById(String id) throws PersistenceException {
        if (id == null) return Optional.empty();

        String sql = "SELECT student_id, register_number, full_name, department, email, cgpa " +
                "FROM students WHERE student_id = ? OR register_number = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.setString(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student s = mapRowToStudent(rs);
                    inMemoryCache.put(s.getStudentId(), s);
                    return Optional.of(s);
                }
            }
        } catch (SQLException e) {
            // Fallback to in-memory cache
            return Optional.ofNullable(inMemoryCache.get(id));
        }
        return Optional.ofNullable(inMemoryCache.get(id));
    }

    @Override
    public List<Student> findAll() throws PersistenceException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, register_number, full_name, department, email, cgpa FROM students";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Student s = mapRowToStudent(rs);
                list.add(s);
                inMemoryCache.put(s.getStudentId(), s);
            }
            return list;
        } catch (SQLException e) {
            return new ArrayList<>(inMemoryCache.values());
        }
    }

    @Override
    public boolean update(Student entity) throws PersistenceException {
        if (entity == null || entity.getStudentId() == null) return false;

        String sql = "UPDATE students SET register_number = ?, full_name = ?, department = ?, email = ?, cgpa = ? " +
                "WHERE student_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, entity.getRegisterNumber());
            ps.setString(2, entity.getFullName());
            ps.setString(3, entity.getDepartment());
            ps.setString(4, entity.getEmail());
            ps.setDouble(5, entity.getCgpa());
            ps.setString(6, entity.getStudentId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                inMemoryCache.put(entity.getStudentId(), entity);
                return true;
            }
        } catch (SQLException e) {
            if (inMemoryCache.containsKey(entity.getStudentId())) {
                inMemoryCache.put(entity.getStudentId(), entity);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean delete(String id) throws PersistenceException {
        if (id == null) return false;

        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            int rows = ps.executeUpdate();
            inMemoryCache.remove(id);
            return rows > 0;
        } catch (SQLException e) {
            return inMemoryCache.remove(id) != null;
        }
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getString("student_id"),
                rs.getString("register_number"),
                rs.getString("full_name"),
                rs.getString("department"),
                rs.getString("email"),
                rs.getDouble("cgpa")
        );
    }
}
