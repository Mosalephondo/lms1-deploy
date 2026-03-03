package com.lms1;

import com.lms1.model.Employee;
import com.lms1.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds the database with sample employees on startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;

    public DataInitializer(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public void run(String... args) {
        if (employeeRepository.count() == 0) {
            employeeRepository.save(new Employee("Mosa", "Engineering", 21, 10));
            employeeRepository.save(new Employee("Thabo", "Human Resources", 21, 10));
            employeeRepository.save(new Employee("Lerato", "Finance", 21, 10));
            employeeRepository.save(new Employee("Sipho", "Marketing", 21, 10));
            System.out.println("=== Sample employees loaded ===");
        }
    }
}
