package com.example.ehealth.controller;

import com.example.ehealth.model.Patient;
import com.example.ehealth.repository.PatientRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET /api/admin/patients -> Admin: view all registered patients
 *
 * Admin's other actions reuse existing endpoints (no separate admin copies
 * needed, since the same data/logic applies):
 *   - Add/update/delete doctor -> POST/PUT/DELETE /api/doctors
 *   - View all appointments    -> GET /api/appointments
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final PatientRepository patientRepository;

    public AdminController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @GetMapping("/patients")
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
}
