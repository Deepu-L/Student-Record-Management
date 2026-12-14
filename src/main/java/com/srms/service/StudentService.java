package com.srms.service;

import com.srms.dto.DashboardStats;
import com.srms.model.Student;

import java.util.List;

/**
 * OOP Demonstration: Interface defining the contract for student management operations.
 */
public interface StudentService {

    List<Student> getAllStudents();

    List<Student> searchAndFilterStudents(String keyword, String department, Integer semester);

    Student getStudentById(Long id);

    Student saveStudent(Student student);

    Student updateStudent(Long id, Student updatedStudent);

    void deleteStudent(Long id);

    List<String> getAvailableDepartments();

    DashboardStats getDashboardStats();
}
