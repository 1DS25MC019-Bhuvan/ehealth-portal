package com.example.ehealth.model;

/**
 * Simple DTO sent back to the frontend after a successful login or
 * registration. "profileId" is the patients.id or doctors.id for that
 * user (null for ADMIN, who has no separate profile table). The frontend
 * stores this in localStorage so it knows which patientId/doctorId to use
 * on later API calls (e.g. booking an appointment).
 */
public class AuthResponse {

    private int userId;
    private String name;
    private String email;
    private String role;
    private Integer profileId; // patientId or doctorId, null for ADMIN

    public AuthResponse() {
    }

    public AuthResponse(int userId, String name, String email, String role, Integer profileId) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.profileId = profileId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getProfileId() {
        return profileId;
    }

    public void setProfileId(Integer profileId) {
        this.profileId = profileId;
    }
}
