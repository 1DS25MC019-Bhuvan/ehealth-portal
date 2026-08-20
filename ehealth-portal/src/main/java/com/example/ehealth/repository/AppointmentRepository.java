package com.example.ehealth.repository;

import com.example.ehealth.model.Appointment;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class AppointmentRepository {

    private final JdbcTemplate jdbcTemplate;

    public AppointmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Joins in patient name and doctor name/specialization for display
    private static final String SELECT_WITH_NAMES =
            "SELECT a.id, a.patient_id, a.doctor_id, a.appointment_date, a.appointment_time, " +
            "       a.reason, a.status, " +
            "       pu.name AS patient_name, " +
            "       du.name AS doctor_name, d.specialization " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id = p.id JOIN users pu ON p.user_id = pu.id " +
            "JOIN doctors d ON a.doctor_id = d.id JOIN users du ON d.user_id = du.id ";

    private Appointment mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        Appointment appt = new Appointment();
        appt.setId(rs.getInt("id"));
        appt.setPatientId(rs.getInt("patient_id"));
        appt.setDoctorId(rs.getInt("doctor_id"));
        appt.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
        appt.setAppointmentTime(rs.getString("appointment_time"));
        appt.setReason(rs.getString("reason"));
        appt.setStatus(rs.getString("status"));
        appt.setPatientName(rs.getString("patient_name"));
        appt.setDoctorName(rs.getString("doctor_name"));
        appt.setSpecialization(rs.getString("specialization"));
        return appt;
    }

    public int save(Appointment appt) {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, appt.getPatientId());
            ps.setInt(2, appt.getDoctorId());
            ps.setDate(3, Date.valueOf(appt.getAppointmentDate()));
            ps.setString(4, appt.getAppointmentTime());
            ps.setString(5, appt.getReason());
            ps.setString(6, appt.getStatus());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public void updateStatus(int id, String status) {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status, id);
    }

    public Appointment findById(int id) {
        String sql = SELECT_WITH_NAMES + "WHERE a.id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapRow, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Appointment> findByPatientId(int patientId) {
        String sql = SELECT_WITH_NAMES + "WHERE a.patient_id = ? ORDER BY a.appointment_date DESC";
        return jdbcTemplate.query(sql, this::mapRow, patientId);
    }

    public List<Appointment> findByDoctorId(int doctorId) {
        String sql = SELECT_WITH_NAMES + "WHERE a.doctor_id = ? ORDER BY a.appointment_date DESC";
        return jdbcTemplate.query(sql, this::mapRow, doctorId);
    }

    // Used by Admin -> "View all appointments"
    public List<Appointment> findAll() {
        String sql = SELECT_WITH_NAMES + "ORDER BY a.appointment_date DESC";
        return jdbcTemplate.query(sql, this::mapRow);
    }
}
