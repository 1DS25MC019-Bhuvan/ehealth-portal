package com.example.ehealth.model;

/**
 * Represents a row in the "doctors" table.
 * Basic identity info (name, email, phone) lives in "users" and is linked
 * here through userId. The name/email/phone fields below are display-only,
 * filled in by the repository via a JOIN with "users".
 */
public class Doctor {

    private int id;
    private int userId;
    private String specialization;
    private String qualification;
    private int experience; // years of experience

    // Denormalized/display-only fields, populated from a JOIN with "users"
    private String name;
    private String email;
    private String phone;

    public Doctor() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
