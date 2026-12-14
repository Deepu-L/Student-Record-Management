package com.srms.dto;

import com.srms.model.Student;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object holding dashboard analytics using Java Collections
 * (List and Map).
 */
public class DashboardStats {

    private final long totalStudents;
    private final long totalDepartments;
    private final Map<String, Long> departmentCounts;
    private final List<Student> recentStudents;
    private final List<String> polymorphicDirectorySummaries;

    public DashboardStats(long totalStudents,
                          long totalDepartments,
                          Map<String, Long> departmentCounts,
                          List<Student> recentStudents,
                          List<String> polymorphicDirectorySummaries) {
        this.totalStudents = totalStudents;
        this.totalDepartments = totalDepartments;
        this.departmentCounts = departmentCounts;
        this.recentStudents = recentStudents;
        this.polymorphicDirectorySummaries = polymorphicDirectorySummaries;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public long getTotalDepartments() {
        return totalDepartments;
    }

    public Map<String, Long> getDepartmentCounts() {
        return departmentCounts;
    }

    public List<Student> getRecentStudents() {
        return recentStudents;
    }

    public List<String> getPolymorphicDirectorySummaries() {
        return polymorphicDirectorySummaries;
    }
}
