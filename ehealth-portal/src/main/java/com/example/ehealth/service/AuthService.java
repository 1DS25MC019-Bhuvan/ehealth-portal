package com.example.ehealth.service;

import com.example.ehealth.model.AuthResponse;
import com.example.ehealth.model.Patient;
import com.example.ehealth.model.User;
import com.example.ehealth.repository.DoctorRepository;
import com.example.ehealth.repository.PatientRepository;
import com.example.ehealth.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Handles registration and login.
 *
 * Note on security: passwords are stored and compared in PLAIN TEXT.
 * This is an ACADEMIC/DEMO authentication system only - NOT production-grade
 * healthcare security. A real system would hash passwords (e.g. BCrypt) and
 * use Spring Security, which this project intentionally avoids to keep
 * things simple for learning purposes.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AuthService(UserRepository userRepository, PatientRepository patientRepository,
                        DoctorRepository doctorRepository) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    /**
     * Registers a new PATIENT. (Doctors and admins are not self-registered -
     * doctors are added by the Admin, and the Admin account is pre-seeded.)
     */
    public AuthResponse registerPatient(String name, String email, String password, String phone,
                                         int age, String gender, String address) {
        validateNotEmpty(name, "Name");
        validateNotEmpty(email, "Email");
        validateNotEmpty(password, "Password");
        validateNotEmpty(phone, "Phone");

        if (userRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setPhone(phone);
        user.setRole("PATIENT");
        int userId = userRepository.save(user);

        Patient patient = new Patient();
        patient.setUserId(userId);
        patient.setAge(age);
        patient.setGender(gender);
        patient.setAddress(address);
        int patientId = patientRepository.save(patient);

        return new AuthResponse(userId, name, email, "PATIENT", patientId);
    }

    /**
     * Logs in any user (patient/doctor/admin) by checking email + password + role
     * all match a row in the "users" table.
     */
    public AuthResponse login(String email, String password, String role) {
        validateNotEmpty(email, "Email");
        validateNotEmpty(password, "Password");

        User user = userRepository.findByEmail(email);
        if (user == null || !user.getPassword().equals(password) || !user.getRole().equalsIgnoreCase(role)) {
            throw new IllegalArgumentException("Invalid email, password, or role");
        }

        Integer profileId = null;
        if ("PATIENT".equalsIgnoreCase(user.getRole())) {
            Patient patient = patientRepository.findByUserId(user.getId());
            profileId = patient != null ? patient.getId() : null;
        } else if ("DOCTOR".equalsIgnoreCase(user.getRole())) {
            var doctor = doctorRepository.findByUserId(user.getId());
            profileId = doctor != null ? doctor.getId() : null;
        }
        // ADMIN has no profile table, profileId stays null

        return new AuthResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), profileId);
    }

    private void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
    }
}
