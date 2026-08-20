package com.example.ehealth.repository;

import com.example.ehealth.model.Doctor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class DoctorRepository {

    private final JdbcTemplate jdbcTemplate;

    public DoctorRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String SELECT_WITH_USER =
            "SELECT d.id, d.user_id, d.specialization, d.qualification, d.experience, " +
            "       u.name, u.email, u.phone " +
            "FROM doctors d JOIN users u ON d.user_id = u.id ";

    private Doctor mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        Doctor doctor = new Doctor();
        doctor.setId(rs.getInt("id"));
        doctor.setUserId(rs.getInt("user_id"));
        doctor.setSpecialization(rs.getString("specialization"));
        doctor.setQualification(rs.getString("qualification"));
        doctor.setExperience(rs.getInt("experience"));
        doctor.setName(rs.getString("name"));
        doctor.setEmail(rs.getString("email"));
        doctor.setPhone(rs.getString("phone"));
        return doctor;
    }

    public int save(Doctor doctor) {
        String sql = "INSERT INTO doctors (user_id, specialization, qualification, experience) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, doctor.getUserId());
            ps.setString(2, doctor.getSpecialization());
            ps.setString(3, doctor.getQualification());
            ps.setInt(4, doctor.getExperience());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public void update(Doctor doctor) {
        String sql = "UPDATE doctors SET specialization = ?, qualification = ?, experience = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                doctor.getSpecialization(),
                doctor.getQualification(),
                doctor.getExperience(),
                doctor.getId());
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM doctors WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public Doctor findById(int id) {
        String sql = SELECT_WITH_USER + "WHERE d.id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapRow, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Doctor findByUserId(int userId) {
        String sql = SELECT_WITH_USER + "WHERE d.user_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapRow, userId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    /**
     * Returns ALL doctors as a List<Doctor>.
     * We deliberately fetch the full list here and do filtering/sorting
     * with Java Streams in the SERVICE layer (see DoctorService), instead
     * of writing separate SQL for every search/sort combination. That's
     * where the Streams requirement of this project is demonstrated.
     */
    public List<Doctor> findAll() {
        String sql = SELECT_WITH_USER + "ORDER BY d.id";
        return jdbcTemplate.query(sql, this::mapRow);
    }
}
