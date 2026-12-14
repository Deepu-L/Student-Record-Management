package com.srms.config;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.srms.model.Student;
import com.srms.repository.StudentRepository;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadInitialStudents(StudentRepository studentRepository) {
        return args -> {
            List<Student> sampleStudents = List.of(
                createStudent("Aarav Sharma", "1AM24AI001", "aarav.sharma@example.com", "9876543201", "Male", "Artificial Intelligence & ML", 3, LocalDate.of(2006, 5, 14), "Jayanagar, Bengaluru"),
                createStudent("Diya Nair", "1AM24CS012", "diya.nair@example.com", "9876543202", "Female", "Computer Science", 3, LocalDate.of(2006, 8, 22), "Indiranagar, Bengaluru"),
                createStudent("Rohan Verma", "1AM23EC045", "rohan.verma@example.com", "9876543203", "Male", "Electrical Engineering", 5, LocalDate.of(2005, 11, 3), "JP Nagar, Bengaluru"),
                createStudent("Ananya Rao", "1AM25AI018", "ananya.rao@example.com", "9876543204", "Female", "Artificial Intelligence & ML", 1, LocalDate.of(2007, 2, 19), "BTM Layout, Bengaluru"),
                createStudent("Karthik Gowda", "1AM22ME027", "karthik.gowda@example.com", "9876543205", "Male", "Mechanical Engineering", 7, LocalDate.of(2004, 7, 9), "Banashankari, Bengaluru"),
                createStudent("Sneha Kulkarni", "1AM24IS009", "sneha.kulkarni@example.com", "9876543206", "Female", "Information Science", 4, LocalDate.of(2006, 1, 28), "Malleshwaram, Bengaluru"),
                createStudent("Vikram Reddy", "1AM23CS033", "vikram.reddy@example.com", "9876543207", "Male", "Computer Science", 5, LocalDate.of(2005, 9, 15), "Electronic City, Bengaluru"),
                createStudent("Meera Iyer", "1AM25EC014", "meera.iyer@example.com", "9876543208", "Female", "Electrical Engineering", 2, LocalDate.of(2007, 4, 6), "Koramangala, Bengaluru"),
                createStudent("Aditya Joshi", "1AM22CV011", "aditya.joshi@example.com", "9876543209", "Male", "Civil Engineering", 8, LocalDate.of(2004, 3, 21), "Rajajinagar, Bengaluru"),
                createStudent("Pooja Shetty", "1AM24AI025", "pooja.shetty@example.com", "9876543210", "Female", "Artificial Intelligence & ML", 3, LocalDate.of(2006, 10, 12), "HSR Layout, Bengaluru"),
                createStudent("Nikhil Patel", "1AM23IS041", "nikhil.patel@example.com", "9876543211", "Male", "Information Science", 6, LocalDate.of(2005, 6, 30), "Whitefield, Bengaluru"),
                createStudent("Kavya Menon", "1AM25CS005", "kavya.menon@example.com", "9876543212", "Female", "Computer Science", 1, LocalDate.of(2007, 8, 17), "Yelahanka, Bengaluru"),
                createStudent("Siddharth Bhat", "1AM24ME019", "siddharth.bhat@example.com", "9876543213", "Male", "Mechanical Engineering", 4, LocalDate.of(2006, 12, 5), "Basavanagudi, Bengaluru"),
                createStudent("Riya Deshmukh", "1AM22AI008", "riya.deshmukh@example.com", "9876543214", "Female", "Artificial Intelligence & ML", 7, LocalDate.of(2004, 11, 24), "Marathahalli, Bengaluru"),
                createStudent("Pranav Hegde", "1AM23CV022", "pranav.hegde@example.com", "9876543215", "Male", "Civil Engineering", 5, LocalDate.of(2005, 4, 11), "Vijayanagar, Bengaluru"),
                createStudent("Tanvi Kapoor", "1AM25IS030", "tanvi.kapoor@example.com", "9876543216", "Female", "Information Science", 2, LocalDate.of(2007, 1, 9), "Hebbal, Bengaluru"),
                createStudent("Arjun Murthy", "1AM22CS050", "arjun.murthy@example.com", "9876543217", "Male", "Computer Science", 8, LocalDate.of(2004, 5, 29), "RT Nagar, Bengaluru"),
                createStudent("Neha Krishnan", "1AM24EC036", "neha.krishnan@example.com", "9876543218", "Female", "Electrical Engineering", 4, LocalDate.of(2006, 9, 2), "Bannerghatta Road, Bengaluru"),
                createStudent("Varun Das", "1AM23ME015", "varun.das@example.com", "9876543219", "Male", "Mechanical Engineering", 6, LocalDate.of(2005, 7, 18), "Kengeri, Bengaluru"),
                createStudent("Ishita Sen", "1AM25CV007", "ishita.sen@example.com", "9876543220", "Female", "Civil Engineering", 1, LocalDate.of(2007, 3, 25), "Sarjapur Road, Bengaluru")
            );

            List<Student> existingStudents = studentRepository.findAll();
            Map<String, Student> existingByUsn = existingStudents.stream()
                    .collect(Collectors.toMap(Student::getUsn, Function.identity(), (a, b) -> a));

            List<Student> newStudents = sampleStudents.stream()
                    .filter(s -> !existingByUsn.containsKey(s.getUsn()))
                    .toList();

            if (!newStudents.isEmpty()) {
                studentRepository.saveAll(newStudents);
                System.out.println("Loaded " + newStudents.size() + " new student records with random marks into MySQL.");
            }

            // Normalize legacy department names & backfill random marks where missing
            List<Student> toUpdate = existingStudents.stream()
                    .filter(s -> normalizeDepartment(s) || !s.hasMarks() || s.getTotalMarks() == 0)
                    .peek(s -> {
                        if (!s.hasMarks() || s.getTotalMarks() == 0) {
                            assignRandomMarks(s);
                        }
                    })
                    .toList();

            if (!toUpdate.isEmpty()) {
                studentRepository.saveAll(toUpdate);
                System.out.println("Updated " + toUpdate.size() + " existing student records.");
            }
        };
    }

    private boolean normalizeDepartment(Student student) {
        String dept = student.getDepartment();
        if (dept == null) return false;
        String updated = switch (dept.trim()) {
            case "Civil" -> "Civil Engineering";
            case "Mechanical" -> "Mechanical Engineering";
            case "AI & ML" -> "Artificial Intelligence & ML";
            case "Electronics" -> "Electrical Engineering";
            default -> dept;
        };
        if (!updated.equals(dept)) {
            student.setDepartment(updated);
            return true;
        }
        return false;
    }

    private Student createStudent(String fullName, String usn, String email, String phone,
                                  String gender, String department, int semester,
                                  LocalDate dob, String address) {
        Student s = new Student();
        s.setFullName(fullName);
        s.setUsn(usn);
        s.setEmail(email);
        s.setPhoneNumber(phone);
        s.setGender(gender);
        s.setDepartment(department);
        s.setSemester(semester);
        s.setDateOfBirth(dob);
        s.setAddress(address);
        assignRandomMarks(s);
        return s;
    }

    private void assignRandomMarks(Student student) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        student.setAllMarks(
                rng.nextInt(48, 100),
                rng.nextInt(48, 100),
                rng.nextInt(48, 100),
                rng.nextInt(48, 100),
                rng.nextInt(48, 100)
        );
    }
}