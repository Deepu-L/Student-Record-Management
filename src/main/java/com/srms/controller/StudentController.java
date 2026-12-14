package com.srms.controller;

import com.srms.dto.DashboardStats;
import com.srms.exception.DuplicateUsnException;
import com.srms.exception.StudentNotFoundException;
import com.srms.model.Student;
import com.srms.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Spring MVC Controller handling Dashboard and all Student CRUD operations.
 */
@Controller
public class StudentController {

    private final StudentService studentService;
    private static final List<Integer> SEMESTERS = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8);
    private static final List<String> GENDERS = Arrays.asList("Male", "Female", "Other");

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        DashboardStats stats = studentService.getDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }

    @GetMapping("/students")
    public String listStudents(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String department,
                               @RequestParam(required = false) Integer semester,
                               Model model) {
        List<Student> students = studentService.searchAndFilterStudents(keyword, department, semester);
        model.addAttribute("students", students);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedDepartment", department);
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("departments", studentService.getAvailableDepartments());
        model.addAttribute("semesters", SEMESTERS);
        model.addAttribute("activePage", "students");
        return "students";
    }

    @GetMapping("/students/new")
    public String showAddStudentForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("isEdit", false);
        populateFormDropdowns(model);
        model.addAttribute("activePage", "add");
        return "student-form";
    }

    @PostMapping("/students/save")
    public String saveStudent(@Valid @ModelAttribute("student") Student student,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            populateFormDropdowns(model);
            model.addAttribute("activePage", "add");
            return "student-form";
        }

        try {
            studentService.saveStudent(student);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Student '" + student.getFullName() + "' added successfully.");
            return "redirect:/students";
        } catch (DuplicateUsnException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("isEdit", false);
            populateFormDropdowns(model);
            model.addAttribute("activePage", "add");
            return "student-form";
        }
    }

    @GetMapping("/students/{id}")
    public String viewStudentDetails(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        model.addAttribute("student", student);
        model.addAttribute("activePage", "students");
        return "student-details";
    }

    @GetMapping("/api/students/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getStudentJson(@PathVariable Long id) {
        try {
            Student student = studentService.getStudentById(id);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("id", student.getId());
            payload.put("usn", student.getUsn());
            payload.put("fullName", student.getFullName());
            payload.put("email", student.getEmail());
            payload.put("phoneNumber", student.getPhoneNumber());
            payload.put("gender", student.getGender());
            payload.put("department", student.getDepartment());
            payload.put("semester", student.getSemester());
            payload.put("dateOfBirth", student.getDateOfBirth() != null ? student.getDateOfBirth().toString() : null);
            payload.put("address", student.getAddress());
            payload.put("roleDescription", student.getRoleDescription());
            payload.put("subject1Marks", student.getSubject1Marks());
            payload.put("subject2Marks", student.getSubject2Marks());
            payload.put("subject3Marks", student.getSubject3Marks());
            payload.put("subject4Marks", student.getSubject4Marks());
            payload.put("subject5Marks", student.getSubject5Marks());
            payload.put("hasMarks", student.hasMarks());
            payload.put("totalMarks", student.getTotalMarks());
            payload.put("percentage", student.getPercentage());
            payload.put("grade", student.getGrade());
            payload.put("resultStatus", student.getResultStatus());
            return ResponseEntity.ok(payload);
        } catch (StudentNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/students/edit/{id}")
    public String showEditStudentForm(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        model.addAttribute("student", student);
        model.addAttribute("isEdit", true);
        populateFormDropdowns(model);
        model.addAttribute("activePage", "students");
        return "student-form";
    }

    @PostMapping("/students/update/{id}")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("student") Student student,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            student.setId(id);
            model.addAttribute("isEdit", true);
            populateFormDropdowns(model);
            model.addAttribute("activePage", "students");
            return "student-form";
        }

        try {
            studentService.updateStudent(id, student);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Student record updated successfully.");
            return "redirect:/students/" + id;
        } catch (DuplicateUsnException ex) {
            student.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("isEdit", true);
            populateFormDropdowns(model);
            model.addAttribute("activePage", "students");
            return "student-form";
        }
    }

    @GetMapping("/students/delete-confirm/{id}")
    public String showDeleteConfirmation(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        model.addAttribute("student", student);
        model.addAttribute("activePage", "students");
        return "delete-confirm";
    }

    @PostMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Student student = studentService.getStudentById(id);
        studentService.deleteStudent(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Student '" + student.getFullName() + "' (" + student.getUsn() + ") deleted.");
        return "redirect:/students";
    }

    private void populateFormDropdowns(Model model) {
        model.addAttribute("departments", studentService.getAvailableDepartments());
        model.addAttribute("semesters", SEMESTERS);
        model.addAttribute("genders", GENDERS);
    }
}
