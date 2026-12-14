package com.srms.service;

import com.srms.dto.DashboardStats;
import com.srms.exception.DuplicateUsnException;
import com.srms.exception.StudentNotFoundException;
import com.srms.model.AdminProfile;
import com.srms.model.Person;
import com.srms.model.Student;
import com.srms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Business logic implementation for StudentService.
 * Demonstrates Collections (List, Set, Map), Polymorphism, and Exception Handling.
 */
@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    // Standard engineering departments available in dropdown menus
    private static final List<String> DEFAULT_DEPARTMENTS = Arrays.asList(
            "Computer Science",
            "Information Science",
            "Electronics & Communication",
            "Electrical Engineering",
            "Mechanical Engineering",
            "Civil Engineering",
            "Artificial Intelligence & ML"
    );

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAllByOrderByIdDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> searchAndFilterStudents(String keyword, String department, Integer semester) {
        String cleanKeyword = (keyword != null) ? keyword.trim() : null;
        String cleanDepartment = (department != null) ? department.trim() : null;
        return studentRepository.searchAndFilter(cleanKeyword, cleanDepartment, semester);
    }

    @Override
    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Override
    public Student saveStudent(Student student) {
        Optional<Student> existing = studentRepository.findByUsnIgnoreCase(student.getUsn());
        if (existing.isPresent()) {
            throw new DuplicateUsnException(student.getUsn());
        }
        return studentRepository.save(student);
    }

    @Override
    public Student updateStudent(Long id, Student updatedStudent) {
        Student existingStudent = getStudentById(id);

        // Ensure USN remains unique when editing
        Optional<Student> usnOwner = studentRepository.findByUsnIgnoreCase(updatedStudent.getUsn());
        if (usnOwner.isPresent() && !usnOwner.get().getId().equals(id)) {
            throw new DuplicateUsnException(updatedStudent.getUsn());
        }

        existingStudent.setFullName(updatedStudent.getFullName());
        existingStudent.setUsn(updatedStudent.getUsn());
        existingStudent.setEmail(updatedStudent.getEmail());
        existingStudent.setPhoneNumber(updatedStudent.getPhoneNumber());
        existingStudent.setGender(updatedStudent.getGender());
        existingStudent.setDepartment(updatedStudent.getDepartment());
        existingStudent.setSemester(updatedStudent.getSemester());
        existingStudent.setDateOfBirth(updatedStudent.getDateOfBirth());
        existingStudent.setAddress(updatedStudent.getAddress());
        existingStudent.setSubject1Marks(updatedStudent.getSubject1Marks());
        existingStudent.setSubject2Marks(updatedStudent.getSubject2Marks());
        existingStudent.setSubject3Marks(updatedStudent.getSubject3Marks());
        existingStudent.setSubject4Marks(updatedStudent.getSubject4Marks());
        existingStudent.setSubject5Marks(updatedStudent.getSubject5Marks());

        return studentRepository.save(existingStudent);
    }

    @Override
    public void deleteStudent(Long id) {
        Student existing = getStudentById(id);
        studentRepository.delete(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAvailableDepartments() {
        // TreeSet keeps unique department names in alphabetical order
        Set<String> departments = new TreeSet<>(DEFAULT_DEPARTMENTS);
        for (Student s : studentRepository.findAll()) {
            if (s.getDepartment() != null && !s.getDepartment().isBlank()) {
                departments.add(s.getDepartment());
            }
        }
        return new ArrayList<>(departments);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStats getDashboardStats() {
        List<Student> allStudents = studentRepository.findAllByOrderByIdDesc();
        long totalStudents = allStudents.size();

        // Map<String, Long> to count students per department
        Map<String, Long> departmentCounts = new LinkedHashMap<>();
        for (Student student : allStudents) {
            String dept = student.getDepartment();
            departmentCounts.put(dept, departmentCounts.getOrDefault(dept, 0L) + 1L);
        }

        // Collect up to 5 most recently added students
        List<Student> recentStudents = allStudents.size() > 5
                ? allStudents.subList(0, 5)
                : allStudents;

        // Runtime Polymorphism demonstration using List<Person>
        List<Person> people = new ArrayList<>();
        people.add(new AdminProfile(
                "System Administrator",
                "admin@college.edu",
                "9000000000",
                "Other",
                LocalDate.of(1990, 1, 1),
                "Admin Block, Campus",
                "ADM-01",
                "Academic Registrar"
        ));
        people.addAll(recentStudents);

        List<String> summaries = new ArrayList<>();
        for (Person person : people) {
            // Calls either AdminProfile.getRoleDescription() or Student.getRoleDescription()
            summaries.add(person.getDirectorySummary());
        }

        return new DashboardStats(
                totalStudents,
                departmentCounts.size(),
                departmentCounts,
                recentStudents,
                summaries
        );
    }
}
