package com.tmc.identity;

import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("postgres")
public class PostgresEmployeeRepository implements EmployeeRepository {
    private final String url;
    private final Properties connectionOptions = new Properties();

    public PostgresEmployeeRepository(
            @Value("${identity.jdbc.url}") String url,
            @Value("${identity.jdbc.user}") String user,
            @Value("${identity.jdbc.password}") String password) {
        if (!url.startsWith("jdbc:postgresql:") || user.isBlank()) {
            throw new IllegalArgumentException("Identity PostgreSQL requires a JDBC URL and user");
        }
        this.url = url;
        connectionOptions.setProperty("user", user);
        connectionOptions.setProperty("password", password);
        connectionOptions.setProperty("connectTimeout", "3");
        connectionOptions.setProperty("socketTimeout", "5");
    }

    @Override
    public List<Employee> findAll() {
        try (var connection = DriverManager.getConnection(url, connectionOptions);
             var statement = connection.prepareStatement(
                 "SELECT id, name, factory_id, active FROM employees ORDER BY id");
             var rows = statement.executeQuery()) {
            var employees = new ArrayList<Employee>();
            while (rows.next()) {
                employees.add(readEmployee(rows));
            }
            return List.copyOf(employees);
        } catch (SQLException error) {
            throw new IllegalStateException("Employee database is unavailable", error);
        }
    }

    @Override
    public Optional<Employee> findById(int id) {
        try (var connection = DriverManager.getConnection(url, connectionOptions);
             var statement = connection.prepareStatement(
                 "SELECT id, name, factory_id, active FROM employees WHERE id = ?")) {
            statement.setInt(1, id);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(readEmployee(rows)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw new IllegalStateException("Employee database is unavailable", error);
        }
    }

    @Override
    public Optional<String> findPasswordHash(int id) {
        try (var connection = DriverManager.getConnection(url, connectionOptions);
             var statement = connection.prepareStatement(
                 "SELECT password_hash FROM employees WHERE id = ?")) {
            statement.setInt(1, id);
            try (var rows = statement.executeQuery()) {
                return rows.next()
                    ? Optional.ofNullable(rows.getString("password_hash"))
                    : Optional.empty();
            }
        } catch (SQLException error) {
            throw new IllegalStateException("Employee database is unavailable", error);
        }
    }

    private Employee readEmployee(ResultSet rows) throws SQLException {
        return new Employee(rows.getInt("id"), rows.getString("name"),
            rows.getInt("factory_id"), rows.getBoolean("active"));
    }
}
