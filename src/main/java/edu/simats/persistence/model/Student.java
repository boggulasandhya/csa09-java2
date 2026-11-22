package edu.simats.persistence.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Domain entity representing a University Student for Generic DAO demonstration.
 */
public class Student implements Serializable {
    private static final long serialVersionUID = 2001L;

    private String studentId;
    private String registerNumber;
    private String fullName;
    private String department;
    private String email;
    private double cgpa;

    public Student() {
    }

    public Student(String studentId, String registerNumber, String fullName, String department, String email, double cgpa) {
        this.studentId = studentId;
        this.registerNumber = registerNumber;
        this.fullName = fullName;
        this.department = department;
        this.email = email;
        this.cgpa = cgpa;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getRegisterNumber() {
        return registerNumber;
    }

    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return String.format("Student[ID=%s, RegNo=%s, Name='%s', Dept='%s', Email='%s', CGPA=%.2f]",
                studentId, registerNumber, fullName, department, email, cgpa);
    }
}
