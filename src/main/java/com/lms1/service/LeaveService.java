package com.lms1.service;

import com.lms1.model.Employee;
import com.lms1.model.LeaveRequest;
import com.lms1.repository.LeaveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeService employeeService;

    public LeaveService(LeaveRepository leaveRepository, EmployeeService employeeService) {
        this.leaveRepository = leaveRepository;
        this.employeeService = employeeService;
    }

    // ===== Feature 1: Leave Application =====

    /**
     * Applies for leave. Validates dates and checks leave balance before saving.
     */
    @Transactional
    public LeaveRequest applyLeave(LeaveRequest leave) {
        // Validate: end date must not be before start date
        if (leave.getEndDate().isBefore(leave.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        // Set status to PENDING
        leave.setStatus("PENDING");

        // Link employee and validate balance
        Employee employee = employeeService.getByName(leave.getEmployeeName())
                .orElseThrow(() -> new NoSuchElementException(
                        "Employee not found: " + leave.getEmployeeName()));

        int daysRequested = leave.getLeaveDays();
        int currentBalance = employee.getLeaveBalance(leave.getLeaveType());

        if (daysRequested > currentBalance) {
            throw new IllegalArgumentException(
                    "Insufficient leave balance. Requested: " + daysRequested
                            + " days, Available: " + currentBalance + " days");
        }

        leave.setEmployee(employee);
        return leaveRepository.save(leave);
    }

    // ===== Feature 2: Leave Approval Workflow =====

    /**
     * Approves a pending leave request and deducts from employee balance.
     */
    @Transactional
    public LeaveRequest approveLeave(Long id) {
        LeaveRequest leave = leaveRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Leave request not found with id: " + id));

        if (!"PENDING".equals(leave.getStatus())) {
            throw new IllegalStateException("Only PENDING leave requests can be approved. Current status: " + leave.getStatus());
        }

        // Deduct leave balance from employee
        Employee employee = leave.getEmployee();
        if (employee != null) {
            boolean deducted = employee.deductLeave(leave.getLeaveType(), leave.getLeaveDays());
            if (!deducted) {
                throw new IllegalStateException("Insufficient leave balance to approve this request");
            }
            employeeService.save(employee);
        }

        leave.setStatus("APPROVED");
        return leaveRepository.save(leave);
    }

    /**
     * Rejects a pending leave request.
     */
    @Transactional
    public LeaveRequest rejectLeave(Long id) {
        LeaveRequest leave = leaveRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Leave request not found with id: " + id));

        if (!"PENDING".equals(leave.getStatus())) {
            throw new IllegalStateException("Only PENDING leave requests can be rejected. Current status: " + leave.getStatus());
        }

        leave.setStatus("REJECTED");
        return leaveRepository.save(leave);
    }

    // ===== Query Methods =====

    public List<LeaveRequest> getAllLeaves() {
        return leaveRepository.findAll();
    }

    public List<LeaveRequest> getLeavesByEmployee(String employeeName) {
        return leaveRepository.findByEmployeeName(employeeName);
    }

    public List<LeaveRequest> getPendingLeaves() {
        return leaveRepository.findByStatus("PENDING");
    }

    public LeaveRequest getLeaveById(Long id) {
        return leaveRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Leave request not found with id: " + id));
    }
}
