package com.srms.model;

import java.time.LocalDate;

/**
 * Second concrete subclass of Person to clearly demonstrate
 * Inheritance and Runtime Polymorphism alongside Student.
 */
public class AdminProfile extends Person {

    private String adminCode;
    private String designation;

    public AdminProfile(String fullName, String email, String phoneNumber,
                        String gender, LocalDate dateOfBirth, String address,
                        String adminCode, String designation) {
        super(fullName, email, phoneNumber, gender, dateOfBirth, address);
        this.adminCode = adminCode;
        this.designation = designation;
    }

    @Override
    public String getRoleDescription() {
        return designation + " [" + adminCode + "]";
    }

    public String getAdminCode() {
        return adminCode;
    }

    public void setAdminCode(String adminCode) {
        this.adminCode = adminCode;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }
}
