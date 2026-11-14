package com.tmc.identity;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;

@Repository
@Profile("!postgres")
public class DemoEmployeeRepository implements EmployeeRepository {
    private final List<Employee> employees = List.of(
        new Employee(1, "Alex Morgan", 1, true),
        new Employee(2, "Jordan Lee", 2, true),
        new Employee(3, "Casey Taylor", 1, false)
    );

    private final String passwordHash =
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("1");

    @Override
    public Optional<String> findPasswordHash(int id) {
        return findById(id).map(employee -> passwordHash);
    }

    public List<Employee> findAll() { return employees; }
    public Optional<Employee> findById(int id) {
        return employees.stream().filter(e -> e.id() == id).findFirst();
    }
}
