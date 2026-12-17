package org.example.dao;

import org.example.db.DatabaseConnection;
import org.example.model.Department;
import org.example.model.Employee;
import org.example.model.Task;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Усі запити до бази даних "Компанія".
 * Значення, які вводить користувач, передаються тільки через PreparedStatement,
 * тому SQL-ін'єкція неможлива.
 */
public class CompanyDao {

    private static final String SELECT_EMPLOYEES = """
            SELECT e.employee_id, e.last_name, e.first_name, e.position,
                   e.department_id, d.name AS department_name
            FROM employees e
            JOIN departments d ON d.department_id = e.department_id
            """;

    private static final String SELECT_TASKS = """
            SELECT t.task_id, t.description, t.employee_id,
                   CONCAT(e.last_name, ' ', e.first_name) AS employee_name
            FROM tasks t
            JOIN employees e ON e.employee_id = t.employee_id
            """;

    private final DatabaseConnection database;

    public CompanyDao(DatabaseConnection database) {
        this.database = database;
    }

    public List<Department> findAllDepartments() throws SQLException {
        String sql = "SELECT department_id, name, phone FROM departments ORDER BY department_id";
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            List<Department> result = new ArrayList<>();
            while (rs.next()) {
                result.add(new Department(rs.getInt("department_id"),
                        rs.getString("name").trim(), rs.getString("phone")));
            }
            return result;
        }
    }

    // 1. Список усіх співробітників
    public List<Employee> findAllEmployees() throws SQLException {
        String sql = SELECT_EMPLOYEES + " ORDER BY e.employee_id";
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            return readEmployees(rs);
        }
    }

    // 2. Список усіх завдань
    public List<Task> findAllTasks() throws SQLException {
        String sql = SELECT_TASKS + " ORDER BY t.task_id";
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            return readTasks(rs);
        }
    }

    // 3. Співробітники зазначеного відділу
    public List<Employee> findEmployeesByDepartment(int departmentId) throws SQLException {
        String sql = SELECT_EMPLOYEES + " WHERE e.department_id = ? ORDER BY e.employee_id";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, departmentId);
            try (ResultSet rs = statement.executeQuery()) {
                return readEmployees(rs);
            }
        }
    }

    // 4. Додати завдання для співробітника, повертає номер нового завдання
    public int addTask(int employeeId, String description) throws SQLException {
        String sql = "INSERT INTO tasks (description, employee_id) VALUES (?, ?)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, description);
            statement.setInt(2, employeeId);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    // 5. Завдання зазначеного співробітника
    public List<Task> findTasksByEmployee(int employeeId) throws SQLException {
        String sql = SELECT_TASKS + " WHERE t.employee_id = ? ORDER BY t.task_id";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            try (ResultSet rs = statement.executeQuery()) {
                return readTasks(rs);
            }
        }
    }

    // 6. Видалити співробітника (його завдання видаляються каскадно, ON DELETE CASCADE)
    public boolean deleteEmployee(int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            return statement.executeUpdate() > 0;
        }
    }

    public Employee findEmployeeById(int employeeId) throws SQLException {
        String sql = SELECT_EMPLOYEES + " WHERE e.employee_id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            try (ResultSet rs = statement.executeQuery()) {
                List<Employee> found = readEmployees(rs);
                return found.isEmpty() ? null : found.get(0);
            }
        }
    }

    public boolean departmentExists(int departmentId) throws SQLException {
        String sql = "SELECT 1 FROM departments WHERE department_id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, departmentId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    private List<Employee> readEmployees(ResultSet rs) throws SQLException {
        List<Employee> result = new ArrayList<>();
        while (rs.next()) {
            result.add(new Employee(
                    rs.getInt("employee_id"),
                    rs.getString("last_name"),
                    rs.getString("first_name"),
                    rs.getString("position"),
                    rs.getInt("department_id"),
                    rs.getString("department_name").trim()));
        }
        return result;
    }

    private List<Task> readTasks(ResultSet rs) throws SQLException {
        List<Task> result = new ArrayList<>();
        while (rs.next()) {
            result.add(new Task(
                    rs.getInt("task_id"),
                    rs.getString("description"),
                    rs.getInt("employee_id"),
                    rs.getString("employee_name")));
        }
        return result;
    }
}
