package com.srms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * OOP Demonstration:
 * - Inheritance: Student extends abstract class Person.
 * - Polymorphism: Overrides getRoleDescription().
 * - Encapsulation: Private fields with validation and getters/setters.
 */
@Entity
@Table(name = "students")
public class Student extends Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "USN is required")
    @Column(name = "usn", nullable = false, unique = true, length = 20)
    private String usn;

    @NotBlank(message = "Department is required")
    @Column(name = "department", nullable = false, length = 80)
    private String department;

    @NotNull(message = "Semester is required")
    @Min(value = 1, message = "Semester must be between 1 and 8")
    @Max(value = 8, message = "Semester must be between 1 and 8")
    @Column(name = "semester", nullable = false)
    private Integer semester;

    @NotNull(message = "Subject 1 marks are required")
    @Min(value = 0, message = "Marks must be between 0 and 100")
    @Max(value = 100, message = "Marks must be between 0 and 100")
    @Column(name = "subject1_marks")
    private Integer subject1Marks;

    @NotNull(message = "Subject 2 marks are required")
    @Min(value = 0, message = "Marks must be between 0 and 100")
    @Max(value = 100, message = "Marks must be between 0 and 100")
    @Column(name = "subject2_marks")
    private Integer subject2Marks;

    @NotNull(message = "Subject 3 marks are required")
    @Min(value = 0, message = "Marks must be between 0 and 100")
    @Max(value = 100, message = "Marks must be between 0 and 100")
    @Column(name = "subject3_marks")
    private Integer subject3Marks;

    @NotNull(message = "Subject 4 marks are required")
    @Min(value = 0, message = "Marks must be between 0 and 100")
    @Max(value = 100, message = "Marks must be between 0 and 100")
    @Column(name = "subject4_marks")
    private Integer subject4Marks;

    @NotNull(message = "Subject 5 marks are required")
    @Min(value = 0, message = "Marks must be between 0 and 100")
    @Max(value = 100, message = "Marks must be between 0 and 100")
    @Column(name = "subject5_marks")
    private Integer subject5Marks;

    // Default constructor
    public Student() {
        super();
    }

    // Parameterized constructor chaining to Person superclass
    public Student(String fullName, String usn, String email, String phoneNumber,
                   String gender, String department, Integer semester,
                   LocalDate dateOfBirth, String address) {
        super(fullName, email, phoneNumber, gender, dateOfBirth, address);
        setUsn(usn);
        this.department = department;
        this.semester = semester;
    }

    // Polymorphic override of abstract method from Person
    @Override
    public String getRoleDescription() {
        return "Student | " + department + " | Sem " + semester;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = (usn != null) ? usn.trim().toUpperCase() : null;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public Integer getSubject1Marks() {
        return subject1Marks;
    }

    public void setSubject1Marks(Integer subject1Marks) {
        this.subject1Marks = subject1Marks;
    }

    public Integer getSubject2Marks() {
        return subject2Marks;
    }

    public void setSubject2Marks(Integer subject2Marks) {
        this.subject2Marks = subject2Marks;
    }

    public Integer getSubject3Marks() {
        return subject3Marks;
    }

    public void setSubject3Marks(Integer subject3Marks) {
        this.subject3Marks = subject3Marks;
    }

    public Integer getSubject4Marks() {
        return subject4Marks;
    }

    public void setSubject4Marks(Integer subject4Marks) {
        this.subject4Marks = subject4Marks;
    }

    public Integer getSubject5Marks() {
        return subject5Marks;
    }

    public void setSubject5Marks(Integer subject5Marks) {
        this.subject5Marks = subject5Marks;
    }

    public void setAllMarks(Integer m1, Integer m2, Integer m3, Integer m4, Integer m5) {
        this.subject1Marks = m1;
        this.subject2Marks = m2;
        this.subject3Marks = m3;
        this.subject4Marks = m4;
        this.subject5Marks = m5;
    }

    @Transient
    public boolean hasMarks() {
        return subject1Marks != null && subject2Marks != null && subject3Marks != null
                && subject4Marks != null && subject5Marks != null;
    }

    @Transient
    public int getTotalMarks() {
        int total = 0;
        for (Integer mark : List.of(
                subject1Marks != null ? subject1Marks : 0,
                subject2Marks != null ? subject2Marks : 0,
                subject3Marks != null ? subject3Marks : 0,
                subject4Marks != null ? subject4Marks : 0,
                subject5Marks != null ? subject5Marks : 0)) {
            total += mark;
        }
        return total;
    }

    @Transient
    public double getPercentage() {
        if (!hasMarks()) {
            return 0.0;
        }
        return Math.round((getTotalMarks() / 500.0) * 1000.0) / 10.0;
    }

    @Transient
    public String getGrade() {
        if (!hasMarks()) {
            return "N/A";
        }
        double pct = getPercentage();
        if (pct >= 90.0) return "A+";
        if (pct >= 80.0) return "A";
        if (pct >= 70.0) return "B+";
        if (pct >= 60.0) return "B";
        if (pct >= 50.0) return "C";
        if (pct >= 40.0) return "D";
        return "F";
    }

    @Transient
    public String getResultStatus() {
        if (!hasMarks()) {
            return "Not Entered";
        }
        boolean allPassed = subject1Marks >= 35 && subject2Marks >= 35 && subject3Marks >= 35
                && subject4Marks >= 35 && subject5Marks >= 35;
        return allPassed ? "Pass" : "Fail";
    }
}
