package com.example.ehealth.controller;

import com.example.ehealth.model.Doctor;
import com.example.ehealth.service.DoctorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * GET  /api/doctors                                  -> list all doctors
 * GET  /api/doctors/{id}                              -> one doctor
 * GET  /api/doctors/search?specialization=Cardiology   -> Streams filter
 * GET  /api/doctors/sorted-by-experience               -> Streams sort
 * POST /api/doctors                                   -> Admin: add doctor
 * PUT  /api/doctors/{id}                               -> Admin: update doctor
 * DELETE /api/doctors/{id}                             -> Admin: delete doctor
 */
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<Doctor> getAllDoctors() {
        return doctorService.getAllDoctors();
    }

    @GetMapping("/sorted-by-experience")
    public List<Doctor> getSortedByExperience() {
        return doctorService.getDoctorsSortedByExperience();
    }

    @GetMapping("/search")
    public List<Doctor> search(@RequestParam String specialization) {
        return doctorService.searchBySpecialization(specialization);
    }

    @GetMapping("/{id}")
    public Doctor getDoctorById(@PathVariable int id) {
        return doctorService.getDoctorById(id);
    }

    @PostMapping
    public Doctor addDoctor(@RequestBody Map<String, Object> body) {
        return doctorService.addDoctor(
                (String) body.get("name"),
                (String) body.get("email"),
                (String) body.get("password"),
                (String) body.get("phone"),
                (String) body.get("specialization"),
                (String) body.get("qualification"),
                body.get("experience") == null ? 0 : Integer.parseInt(body.get("experience").toString())
        );
    }

    @PutMapping("/{id}")
    public Doctor updateDoctor(@PathVariable int id, @RequestBody Map<String, Object> body) {
        return doctorService.updateDoctor(
                id,
                (String) body.get("specialization"),
                (String) body.get("qualification"),
                body.get("experience") == null ? 0 : Integer.parseInt(body.get("experience").toString())
        );
    }

    @DeleteMapping("/{id}")
    public Map<String, String> deleteDoctor(@PathVariable int id) {
        doctorService.deleteDoctor(id);
        return Map.of("message", "Doctor deleted successfully");
    }
}
