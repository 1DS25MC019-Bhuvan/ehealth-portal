package com.example.ehealth.model;

/**
 * Represents a row in the "patients" table.
 * Holds patient-specific details. Basic identity info (name, email, phone)
 * lives in the "users" table and is linked here through userId.
 *
 * The name/email/phone fields below are NOT columns in the "patients" table -
 * they are filled in by the repository (via a JOIN with "users") purely so
 * the frontend has a convenient single object to display. This is a common,
 * simple pattern and does not require JPA/Hibernate to achieve.
 */
public class Patient {

    private int id;
    private int userId;
    private int age;
    private String gender;
    private String address;

    // Denormalized/display-only fields, populated from a JOIN with "users"
    private String name;
    private String email;
    private String phone;

    public Patient() {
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

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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
