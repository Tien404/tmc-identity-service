package com.tmc.identity;

import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class Authenticator {
    private final EmployeeRepository employees;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

    public Authenticator(EmployeeRepository employees) {
        this.employees = employees;
    }

    public Optional<Employee> authenticate(int employeeId, String password) {
        var employee = findActiveEmployee(employeeId);
        if (employee.isEmpty()) return Optional.empty();
        return employees.findPasswordHash(employeeId)
            .filter(hash -> passwords.matches(password, hash))
            .flatMap(hash -> employee);
    }

    public Optional<Employee> findActiveEmployee(int employeeId) {
        return employees.findById(employeeId).filter(Employee::active);
    }
}
