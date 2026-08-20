package com.example.ehealth.service;

import com.example.ehealth.exception.ResourceNotFoundException;
import com.example.ehealth.model.Appointment;
import com.example.ehealth.model.Prescription;
import com.example.ehealth.repository.AppointmentRepository;
import com.example.ehealth.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository,
                                AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // Doctor -> "Add prescription" (only allowed once the appointment is COMPLETED)
    public Prescription addPrescription(int appointmentId, String medicine, String dosage,
                                         String duration, String instructions) {
        if (medicine == null || medicine.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine cannot be empty");
        }

        Appointment appt = appointmentRepository.findById(appointmentId);
        if (appt == null) {
            throw new ResourceNotFoundException("Appointment not found with id: " + appointmentId);
        }
        if (!"COMPLETED".equals(appt.getStatus())) {
            throw new IllegalArgumentException("Prescription can only be added for a COMPLETED appointment");
        }

        Prescription prescription = new Prescription();
        prescription.setAppointmentId(appointmentId);
        prescription.setPatientId(appt.getPatientId());
        prescription.setDoctorId(appt.getDoctorId());
        prescription.setMedicine(medicine);
        prescription.setDosage(dosage);
        prescription.setDuration(duration);
        prescription.setInstructions(instructions);

        int id = prescriptionRepository.save(prescription);
        return prescriptionRepository.findByAppointmentId(appointmentId).stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(prescription);
    }

    // Patient -> "View prescriptions". COLLECTIONS: List<Prescription>
    public List<Prescription> getByPatient(int patientId) {
        return prescriptionRepository.findByPatientId(patientId);
    }
}
