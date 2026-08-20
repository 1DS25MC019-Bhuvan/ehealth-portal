package com.example.ehealth.repository;

import com.example.ehealth.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/**
 * Handles all SQL for the "users" table using Spring's JdbcTemplate.
 *
 * How JdbcTemplate works (in short):
 *  - You write the raw SQL yourself (no magic, no auto-generated queries).
 *  - jdbcTemplate.query(...) runs a SELECT and uses a "RowMapper" lambda to
 *    convert each row of the ResultSet into a Java object.
 *  - jdbcTemplate.update(...) runs an INSERT/UPDATE/DELETE and returns the
 *    number of rows affected.
 *  - Spring Boot auto-configures the JdbcTemplate bean for us using the
 *    datasource settings in application.properties, so we just @Autowire it.
 */
@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Converts one row of the "users" table into a User object
    private User mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        return user;
    }

    /**
     * Inserts a new user and returns the auto-generated id.
     * KeyHolder is how JdbcTemplate hands back an AUTO_INCREMENT id.
     */
    public int save(User user) {
        String sql = "INSERT INTO users (name, email, password, phone, role) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapRow, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try {
            return jdbcTemplate.queryForObject(sql, this::mapRow, email);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<User> findByRole(String role) {
        String sql = "SELECT * FROM users WHERE role = ?";
        return jdbcTemplate.query(sql, this::mapRow, role);
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}
