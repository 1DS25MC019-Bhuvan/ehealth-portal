package com.example.ehealth.service;

import com.example.ehealth.exception.ResourceNotFoundException;
import com.example.ehealth.model.Appointment;
import com.example.ehealth.repository.AppointmentRepository;
import com.example.ehealth.repository.DoctorRepository;
import com.example.ehealth.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                               PatientRepository patientRepository,
                               DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    // Patient -> "Book appointment"
    public Appointment bookAppointment(int patientId, int doctorId, LocalDate date, String time, String reason) {
        if (date == null) {
            throw new IllegalArgumentException("Appointment date cannot be empty");
        }
        if (time == null || time.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment time cannot be empty");
        }
        if (patientRepository.findById(patientId) == null) {
            throw new ResourceNotFoundException("Patient not found with id: " + patientId);
        }
        if (doctorRepository.findById(doctorId) == null) {
            throw new ResourceNotFoundException("Doctor not found with id: " + doctorId);
        }

        Appointment appt = new Appointment();
        appt.setPatientId(patientId);
        appt.setDoctorId(doctorId);
        appt.setAppointmentDate(date);
        appt.setAppointmentTime(time);
        appt.setReason(reason);
        appt.setStatus("PENDING");

        int id = appointmentRepository.save(appt);
        return appointmentRepository.findById(id);
    }

    // COLLECTIONS: List<Appointment> is the natural type for "a patient's appointments"
    public List<Appointment> getByPatient(int patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    public List<Appointment> getByDoctor(int doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    // Admin -> "View all appointments"
    public List<Appointment> getAll() {
        return appointmentRepository.findAll();
    }

    public Appointment getById(int id) {
        Appointment appt = appointmentRepository.findById(id);
        if (appt == null) {
            throw new ResourceNotFoundException("Appointment not found with id: " + id);
        }
        return appt;
    }

    // Doctor -> "Accept appointment"
    public Appointment accept(int id) {
        Appointment appt = getById(id);
        requireStatus(appt, "PENDING", "accepted");
        appointmentRepository.updateStatus(id, "ACCEPTED");
        return appointmentRepository.findById(id);
    }

    // Doctor -> "Reject appointment"
    public Appointment reject(int id) {
        Appointment appt = getById(id);
        requireStatus(appt, "PENDING", "rejected");
        appointmentRepository.updateStatus(id, "REJECTED");
        return appointmentRepository.findById(id);
    }

    // Doctor -> "Complete appointment" (must have been accepted first)
    public Appointment complete(int id) {
        Appointment appt = getById(id);
        requireStatus(appt, "ACCEPTED", "completed");
        appointmentRepository.updateStatus(id, "COMPLETED");
        return appointmentRepository.findById(id);
    }

    /**
     * STREAMS EXAMPLE 3: count how many of a doctor's appointments are
     * still PENDING - useful for a quick "you have 3 appointments waiting"
     * badge on the doctor dashboard.
     */
    public long countPendingForDoctor(int doctorId) {
        List<Appointment> appointments = appointmentRepository.findByDoctorId(doctorId);
        return appointments.stream()
                .filter(a -> a.getStatus().equals("PENDING"))
                .count();
    }

    private void requireStatus(Appointment appt, String requiredStatus, String action) {
        if (!appt.getStatus().equals(requiredStatus)) {
            throw new IllegalArgumentException(
                    "Appointment cannot be " + action + " because its current status is " + appt.getStatus());
        }
    }
}
