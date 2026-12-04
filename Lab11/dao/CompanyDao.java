package dao;

import db.DatabaseConnection;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CompanyDao {

    public record Department(int id, String name, String phone) {
    }

    public record Employee(int id, String lastName, String firstName, String position,
                           int departmentId, String departmentName) {
    }

    public record Task(int id, String description, int employeeId, String employeeFullName) {
    }

    private final DatabaseConnection db;

    public CompanyDao(DatabaseConnection db) {
        this.db = db;
    }

    public boolean initializeIfNeeded(Path schemaPath) throws SQLException, IOException {
        try (Connection conn = db.getConnection()) {
            try (ResultSet rs = conn.getMetaData().getTables(null, null, "departments", new String[]{"TABLE"})) {
                if (rs.next()) {
                    return false;
                }
            }

            String sql = Files.readString(schemaPath, StandardCharsets.UTF_8);
            boolean oldAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                for (String rawStatement : sql.split(";")) {
                    String trimmed = rawStatement.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(oldAutoCommit);
            }
        }
    }

    public List<Department> findAllDepartments() throws SQLException {
        String sql = "SELECT department_id, name, phone FROM departments ORDER BY department_id";
        List<Department> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Department(
                        rs.getInt("department_id"),
                        rs.getString("name").trim(),
                        rs.getString("phone") != null ? rs.getString("phone").trim() : null
                ));
            }
        }
        return result;
    }

    public List<Employee> findAllEmployees() throws SQLException {
        String sql = """
                SELECT e.employee_id, e.last_name, e.first_name, e.position,
                       e.department_id, d.name AS department_name
                FROM employees e
                JOIN departments d ON e.department_id = d.department_id
                ORDER BY e.employee_id
                """;
        List<Employee> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapEmployee(rs));
            }
        }
        return result;
    }

    public List<Employee> findEmployeesByDepartment(int departmentId) throws SQLException {
        String sql = """
                SELECT e.employee_id, e.last_name, e.first_name, e.position,
                       e.department_id, d.name AS department_name
                FROM employees e
                JOIN departments d ON e.department_id = d.department_id
                WHERE e.department_id = ?
                ORDER BY e.employee_id
                """;
        List<Employee> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapEmployee(rs));
                }
            }
        }
        return result;
    }

    public List<Task> findAllTasks() throws SQLException {
        String sql = """
                SELECT t.task_id, t.description, t.employee_id,
                       e.last_name || ' ' || e.first_name AS full_name
                FROM tasks t
                JOIN employees e ON t.employee_id = e.employee_id
                ORDER BY t.task_id
                """;
        List<Task> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapTask(rs));
            }
        }
        return result;
    }

    public List<Task> findTasksByEmployee(int employeeId) throws SQLException {
        String sql = """
                SELECT t.task_id, t.description, t.employee_id,
                       e.last_name || ' ' || e.first_name AS full_name
                FROM tasks t
                JOIN employees e ON t.employee_id = e.employee_id
                WHERE t.employee_id = ?
                ORDER BY t.task_id
                """;
        List<Task> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapTask(rs));
                }
            }
        }
        return result;
    }

    public int addTask(int employeeId, String description) throws SQLException {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Task description cannot be empty.");
        }
        if (description.length() > 50) {
            throw new IllegalArgumentException("Task description must be at most 50 characters.");
        }

        String sql = "INSERT INTO tasks (description, employee_id) VALUES (?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, description.trim());
            ps.setInt(2, employeeId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean deleteEmployee(int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            return ps.executeUpdate() > 0;
        }
    }

    private Employee mapEmployee(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("employee_id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("position"),
                rs.getInt("department_id"),
                rs.getString("department_name").trim()
        );
    }

    private Task mapTask(ResultSet rs) throws SQLException {
        return new Task(
                rs.getInt("task_id"),
                rs.getString("description"),
                rs.getInt("employee_id"),
                rs.getString("full_name")
        );
    }
}