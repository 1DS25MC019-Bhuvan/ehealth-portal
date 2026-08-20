package com.example.ehealth.controller;

import com.example.ehealth.model.Prescription;
import com.example.ehealth.service.PrescriptionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * POST /api/prescriptions                        -> Doctor: add prescription
 * GET  /api/prescriptions/patient/{patientId}     -> Patient: view prescriptions
 */
@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping
    public Prescription add(@RequestBody Map<String, Object> body) {
        int appointmentId = Integer.parseInt(body.get("appointmentId").toString());
        String medicine = (String) body.get("medicine");
        String dosage = (String) body.get("dosage");
        String duration = (String) body.get("duration");
        String instructions = (String) body.get("instructions");

        return prescriptionService.addPrescription(appointmentId, medicine, dosage, duration, instructions);
    }

    @GetMapping("/patient/{patientId}")
    public List<Prescription> getByPatient(@PathVariable int patientId) {
        return prescriptionService.getByPatient(patientId);
    }
}
