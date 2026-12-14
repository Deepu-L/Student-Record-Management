package com.srms;

import com.srms.model.AdminProfile;
import com.srms.model.Person;
import com.srms.model.Student;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests verifying Java OOP behavior (Inheritance, Polymorphism, Encapsulation).
 */
class StudentRecordManagementApplicationTests {

    @Test
    void testStudentPolymorphismAndEncapsulation() {
        Person student = new Student(
                "Aarav Sharma",
                "1rv23cs001",
                "aarav@college.edu",
                "9876543210",
                "Male",
                "Computer Science",
                4,
                LocalDate.of(2004, 5, 14),
                "Bengaluru"
        );

        assertTrue(student.getRoleDescription().contains("Computer Science"));
        assertEquals("1RV23CS001", ((Student) student).getUsn());
    }

    @Test
    void testAdminProfilePolymorphism() {
        Person admin = new AdminProfile(
                "Registrar",
                "admin@college.edu",
                "9000000000",
                "Other",
                LocalDate.of(1990, 1, 1),
                "Campus",
                "ADM-01",
                "Academic Registrar"
        );

        assertEquals("Academic Registrar [ADM-01]", admin.getRoleDescription());
    }

    @Test
    void testFiveSubjectMarksCalculations() {
        Student student = new Student();
        assertEquals("Not Entered", student.getResultStatus());
        assertEquals("N/A", student.getGrade());

        student.setAllMarks(92, 88, 95, 90, 85);
        assertTrue(student.hasMarks());
        assertEquals(450, student.getTotalMarks());
        assertEquals(90.0, student.getPercentage());
        assertEquals("A+", student.getGrade());
        assertEquals("Pass", student.getResultStatus());

        student.setSubject3Marks(30);
        assertEquals("Fail", student.getResultStatus());
    }
}
