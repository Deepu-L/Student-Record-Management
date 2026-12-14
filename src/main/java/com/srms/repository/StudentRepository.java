package com.srms.repository;

import com.srms.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Student entity CRUD and search operations.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUsnIgnoreCase(String usn);

    List<Student> findAllByOrderByIdDesc();

    @Query("SELECT s FROM Student s WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.usn) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:department IS NULL OR :department = '' OR s.department = :department) AND " +
           "(:semester IS NULL OR s.semester = :semester) " +
           "ORDER BY s.id DESC")
    List<Student> searchAndFilter(@Param("keyword") String keyword,
                                  @Param("department") String department,
                                  @Param("semester") Integer semester);
}
