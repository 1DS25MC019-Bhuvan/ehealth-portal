package com.example.ehealth.controller;

import com.example.ehealth.model.Appointment;
import com.example.ehealth.service.AppointmentService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * POST /api/appointments                          -> Patient: book appointment
 * GET  /api/appointments/patient/{patientId}       -> Patient: view own appointments
 * GET  /api/appointments/doctor/{doctorId}         -> Doctor: view assigned appointments
 * GET  /api/appointments                           -> Admin: view all appointments
 * PUT  /api/appointments/{id}/accept               -> Doctor: accept
 * PUT  /api/appointments/{id}/reject               -> Doctor: reject
 * PUT  /api/appointments/{id}/complete             -> Doctor: complete
 * GET  /api/appointments/doctor/{doctorId}/pending-count -> Streams count example
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public Appointment book(@RequestBody Map<String, Object> body) {
        int patientId = Integer.parseInt(body.get("patientId").toString());
        int doctorId = Integer.parseInt(body.get("doctorId").toString());
        LocalDate date = LocalDate.parse((String) body.get("appointmentDate")); // expects "YYYY-MM-DD"
        String time = (String) body.get("appointmentTime");
        String reason = (String) body.get("reason");

        return appointmentService.bookAppointment(patientId, doctorId, date, time, reason);
    }

    @GetMapping("/patient/{patientId}")
    public List<Appointment> getByPatient(@PathVariable int patientId) {
        return appointmentService.getByPatient(patientId);
    }

    @GetMapping("/doctor/{doctorId}")
    public List<Appointment> getByDoctor(@PathVariable int doctorId) {
        return appointmentService.getByDoctor(doctorId);
    }

    @GetMapping
    public List<Appointment> getAll() {
        return appointmentService.getAll();
    }

    @GetMapping("/doctor/{doctorId}/pending-count")
    public Map<String, Long> getPendingCount(@PathVariable int doctorId) {
        return Map.of("pendingCount", appointmentService.countPendingForDoctor(doctorId));
    }

    @PutMapping("/{id}/accept")
    public Appointment accept(@PathVariable int id) {
        return appointmentService.accept(id);
    }

    @PutMapping("/{id}/reject")
    public Appointment reject(@PathVariable int id) {
        return appointmentService.reject(id);
    }

    @PutMapping("/{id}/complete")
    public Appointment complete(@PathVariable int id) {
        return appointmentService.complete(id);
    }
}
