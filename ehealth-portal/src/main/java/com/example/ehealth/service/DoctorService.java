package com.example.ehealth.service;

import com.example.ehealth.exception.ResourceNotFoundException;
import com.example.ehealth.model.Doctor;
import com.example.ehealth.model.User;
import com.example.ehealth.repository.DoctorRepository;
import com.example.ehealth.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorService(DoctorRepository doctorRepository, UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    /**
     * COLLECTIONS: findAll() returns a List<Doctor> - the natural collection
     * type for "many rows of the same kind of thing". We keep working with
     * this List all the way up to the controller and out to the frontend as
     * a JSON array.
     */
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor getDoctorById(int id) {
        Doctor doctor = doctorRepository.findById(id);
        if (doctor == null) {
            throw new ResourceNotFoundException("Doctor not found with id: " + id);
        }
        return doctor;
    }

    /**
     * STREAMS EXAMPLE 1: search doctors by specialization.
     * We load the full list once, then use .stream().filter(...) instead of
     * writing a new SQL query for every possible search - this keeps the
     * repository simple and shows Streams doing real filtering work.
     */
    public List<Doctor> searchBySpecialization(String specialization) {
        if (specialization == null || specialization.trim().isEmpty()) {
            throw new IllegalArgumentException("Specialization cannot be empty");
        }
        List<Doctor> allDoctors = doctorRepository.findAll();

        return allDoctors.stream()
                .filter(d -> d.getSpecialization().equalsIgnoreCase(specialization.trim()))
                .toList();
    }

    /**
     * STREAMS EXAMPLE 2: sort doctors by years of experience, most
     * experienced first. Comparator.comparing + .reversed() builds a
     * descending comparator without writing a custom Comparator class.
     */
    public List<Doctor> getDoctorsSortedByExperience() {
        List<Doctor> allDoctors = doctorRepository.findAll();

        return allDoctors.stream()
                .sorted(Comparator.comparing(Doctor::getExperience).reversed())
                .toList();
    }

    /**
     * Admin -> "Add doctor". Creates the linked users row (role = DOCTOR)
     * first, then the doctors row - mirroring how patient registration works.
     */
    public Doctor addDoctor(String name, String email, String password, String phone,
                             String specialization, String qualification, int experience) {
        validateNotEmpty(name, "Name");
        validateNotEmpty(email, "Email");
        validateNotEmpty(specialization, "Specialization");

        if (userRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password == null || password.isBlank() ? "doctor123" : password);
        user.setPhone(phone);
        user.setRole("DOCTOR");
        int userId = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUserId(userId);
        doctor.setSpecialization(specialization);
        doctor.setQualification(qualification);
        doctor.setExperience(experience);
        int doctorId = doctorRepository.save(doctor);

        return doctorRepository.findById(doctorId);
    }

    // Admin -> "Update doctor" (specialization/qualification/experience only;
    // name/email/phone changes would go through the users table if needed)
    public Doctor updateDoctor(int id, String specialization, String qualification, int experience) {
        validateNotEmpty(specialization, "Specialization");
        Doctor doctor = getDoctorById(id); // throws if not found
        doctor.setSpecialization(specialization);
        doctor.setQualification(qualification);
        doctor.setExperience(experience);
        doctorRepository.update(doctor);
        return doctorRepository.findById(id);
    }

    // Admin -> "Delete doctor". Removes both the doctor row and the linked user row.
    public void deleteDoctor(int id) {
        Doctor doctor = getDoctorById(id); // throws if not found
        doctorRepository.deleteById(id);
        userRepository.deleteById(doctor.getUserId());
    }

    private void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
    }
}
