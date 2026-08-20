package com.example.ehealth.repository;

import com.example.ehealth.model.Prescription;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class PrescriptionRepository {

    private final JdbcTemplate jdbcTemplate;

    public PrescriptionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String SELECT_WITH_NAMES =
            "SELECT pr.id, pr.appointment_id, pr.patient_id, pr.doctor_id, pr.medicine, " +
            "       pr.dosage, pr.duration, pr.instructions, " +
            "       pu.name AS patient_name, du.name AS doctor_name " +
            "FROM prescriptions pr " +
            "JOIN patients p ON pr.patient_id = p.id JOIN users pu ON p.user_id = pu.id " +
            "JOIN doctors d ON pr.doctor_id = d.id JOIN users du ON d.user_id = du.id ";

    private Prescription mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        Prescription p = new Prescription();
        p.setId(rs.getInt("id"));
        p.setAppointmentId(rs.getInt("appointment_id"));
        p.setPatientId(rs.getInt("patient_id"));
        p.setDoctorId(rs.getInt("doctor_id"));
        p.setMedicine(rs.getString("medicine"));
        p.setDosage(rs.getString("dosage"));
        p.setDuration(rs.getString("duration"));
        p.setInstructions(rs.getString("instructions"));
        p.setPatientName(rs.getString("patient_name"));
        p.setDoctorName(rs.getString("doctor_name"));
        return p;
    }

    public int save(Prescription p) {
        String sql = "INSERT INTO prescriptions (appointment_id, patient_id, doctor_id, medicine, dosage, duration, instructions) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, p.getAppointmentId());
            ps.setInt(2, p.getPatientId());
            ps.setInt(3, p.getDoctorId());
            ps.setString(4, p.getMedicine());
            ps.setString(5, p.getDosage());
            ps.setString(6, p.getDuration());
            ps.setString(7, p.getInstructions());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Prescription> findByPatientId(int patientId) {
        String sql = SELECT_WITH_NAMES + "WHERE pr.patient_id = ? ORDER BY pr.id DESC";
        return jdbcTemplate.query(sql, this::mapRow, patientId);
    }

    public List<Prescription> findByAppointmentId(int appointmentId) {
        String sql = SELECT_WITH_NAMES + "WHERE pr.appointment_id = ?";
        return jdbcTemplate.query(sql, this::mapRow, appointmentId);
    }
}
