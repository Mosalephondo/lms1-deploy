package com.lms1.service;

import com.lms1.model.Employee;
import com.lms1.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public Employee addEmployee(Employee employee) {
        return repository.save(employee);
    }

    public List<Employee> getAllEmployees() {
        return repository.findAll();
    }

    public Employee getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Employee not found with id: " + id));
    }

    public Optional<Employee> getByName(String name) {
        return repository.findByName(name);
    }

    /**
     * Calculates the remaining leave balance for a given employee and leave type.
     */
    public int calculateLeaveBalance(Long employeeId, String leaveType) {
        Employee employee = getById(employeeId);
        return employee.getLeaveBalance(leaveType);
    }

    public Employee save(Employee employee) {
        return repository.save(employee);
    }
}
