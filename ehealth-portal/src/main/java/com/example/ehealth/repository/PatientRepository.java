package com.example.ehealth.repository;

import com.example.ehealth.model.Patient;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class PatientRepository {

    private final JdbcTemplate jdbcTemplate;

    public PatientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Joins patients with users so we get name/email/phone in one go
    private static final String SELECT_WITH_USER =
            "SELECT p.id, p.user_id, p.age, p.gender, p.address, " +
            "       u.name, u.email, u.phone " +
            "FROM patients p JOIN users u ON p.user_id = u.id ";

    private Patient mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        Patient patient = new Patient();
        patient.setId(rs.getInt("id"));
        patient.setUserId(rs.getInt("user_id"));
        patient.setAge(rs.getInt("age"));
        patient.setGender(rs.getString("gender"));
        patient.setAddress(rs.getString("address"));
        patient.setName(rs.getString("name"));
        patient.setEmail(rs.getString("email"));
        patient.setPhone(rs.getString("phone"));
        return patient;
    }

    public int save(Patient patient) {
        String sql = "INSERT INTO patients (user_id, age, gender, address) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, patient.getUserId());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getAddress());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public Patient findById(int id) {
        String sql = SELECT_WITH_USER + "WHERE p.id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapRow, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Patient findByUserId(int userId) {
        String sql = SELECT_WITH_USER + "WHERE p.user_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapRow, userId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Used by Admin -> "View patients"
    public List<Patient> findAll() {
        String sql = SELECT_WITH_USER + "ORDER BY p.id";
        return jdbcTemplate.query(sql, this::mapRow);
    }
}
