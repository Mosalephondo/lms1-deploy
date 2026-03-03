package com.lms1.service;

import com.lms1.model.Employee;
import com.lms1.model.LeaveRequest;
import com.lms1.repository.EmployeeRepository;
import com.lms1.repository.LeaveRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Tests for LeaveService.
 * Tests core functions: leave application, approval workflow, balance calculation.
 */
@SpringBootTest
@Transactional
class LeaveServiceTest {

    @Autowired
    private LeaveService leaveService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        leaveRepository.deleteAll();
        employeeRepository.deleteAll();
        testEmployee = employeeService.addEmployee(new Employee("Mosa", "Engineering", 21, 10));
    }

    // =============================================
    // TEST: Leave Balance Calculation
    // =============================================

    @Test
    @DisplayName("TC-01: Initial annual leave balance should be 21 days")
    void testInitialAnnualLeaveBalance() {
        int balance = employeeService.calculateLeaveBalance(testEmployee.getId(), "ANNUAL");
        assertEquals(21, balance, "New employee should have 21 annual leave days");
    }

    @Test
    @DisplayName("TC-02: Initial sick leave balance should be 10 days")
    void testInitialSickLeaveBalance() {
        int balance = employeeService.calculateLeaveBalance(testEmployee.getId(), "SICK");
        assertEquals(10, balance, "New employee should have 10 sick leave days");
    }

    @Test
    @DisplayName("TC-03: Leave balance should decrease after approved leave")
    void testLeaveBalanceDecreasesAfterApproval() {
        // Apply for 3 days annual leave
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 4), "Vacation");
        LeaveRequest saved = leaveService.applyLeave(leave);
        leaveService.approveLeave(saved.getId());

        int balance = employeeService.calculateLeaveBalance(testEmployee.getId(), "ANNUAL");
        assertEquals(18, balance, "Balance should be 21 - 3 = 18 after approving 3 days");
    }

    @Test
    @DisplayName("TC-04: Leave balance should NOT decrease after rejected leave")
    void testLeaveBalanceUnchangedAfterRejection() {
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 4), "Vacation");
        LeaveRequest saved = leaveService.applyLeave(leave);
        leaveService.rejectLeave(saved.getId());

        int balance = employeeService.calculateLeaveBalance(testEmployee.getId(), "ANNUAL");
        assertEquals(21, balance, "Balance should remain 21 after rejection");
    }

    // =============================================
    // TEST: Leave Application (Feature 1)
    // =============================================

    @Test
    @DisplayName("TC-05: Successfully apply for leave")
    void testApplyLeave() {
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 12), "Family event");
        LeaveRequest saved = leaveService.applyLeave(leave);

        assertNotNull(saved.getId(), "Saved leave should have an ID");
        assertEquals("PENDING", saved.getStatus(), "New leave should be PENDING");
        assertEquals("Mosa", saved.getEmployeeName());
        assertEquals(3, saved.getLeaveDays(), "March 10-12 inclusive = 3 days");
    }

    @Test
    @DisplayName("TC-06: Reject leave application when end date is before start date")
    void testApplyLeaveInvalidDates() {
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 3, 15), LocalDate.of(2026, 3, 10), "Invalid");

        assertThrows(IllegalArgumentException.class,
                () -> leaveService.applyLeave(leave),
                "Should throw when end date is before start date");
    }

    @Test
    @DisplayName("TC-07: Reject leave application when insufficient balance")
    void testApplyLeaveInsufficientBalance() {
        // Try to apply for 25 days (balance is only 21)
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 25), "Long vacation");

        assertThrows(IllegalArgumentException.class,
                () -> leaveService.applyLeave(leave),
                "Should throw when requesting more days than available");
    }

    @Test
    @DisplayName("TC-08: Reject leave application for non-existent employee")
    void testApplyLeaveNonExistentEmployee() {
        LeaveRequest leave = new LeaveRequest("NonExistent", "ANNUAL",
                LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 12), "Test");

        assertThrows(NoSuchElementException.class,
                () -> leaveService.applyLeave(leave),
                "Should throw for unknown employee");
    }

    // =============================================
    // TEST: Leave Approval Workflow (Feature 2)
    // =============================================

    @Test
    @DisplayName("TC-09: Successfully approve a pending leave request")
    void testApproveLeave() {
        LeaveRequest leave = new LeaveRequest("Mosa", "SICK",
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 2), "Flu");
        LeaveRequest saved = leaveService.applyLeave(leave);

        LeaveRequest approved = leaveService.approveLeave(saved.getId());
        assertEquals("APPROVED", approved.getStatus(), "Status should be APPROVED");
    }

    @Test
    @DisplayName("TC-10: Successfully reject a pending leave request")
    void testRejectLeave() {
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 3), "Trip");
        LeaveRequest saved = leaveService.applyLeave(leave);

        LeaveRequest rejected = leaveService.rejectLeave(saved.getId());
        assertEquals("REJECTED", rejected.getStatus(), "Status should be REJECTED");
    }

    @Test
    @DisplayName("TC-11: Cannot approve an already approved leave")
    void testCannotApproveAlreadyApproved() {
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 2), "Test");
        LeaveRequest saved = leaveService.applyLeave(leave);
        leaveService.approveLeave(saved.getId());

        assertThrows(IllegalStateException.class,
                () -> leaveService.approveLeave(saved.getId()),
                "Should not approve already approved leave");
    }

    @Test
    @DisplayName("TC-12: Cannot reject an already rejected leave")
    void testCannotRejectAlreadyRejected() {
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 5, 5), LocalDate.of(2026, 5, 6), "Test");
        LeaveRequest saved = leaveService.applyLeave(leave);
        leaveService.rejectLeave(saved.getId());

        assertThrows(IllegalStateException.class,
                () -> leaveService.rejectLeave(saved.getId()),
                "Should not reject already rejected leave");
    }

    // =============================================
    // TEST: Query Methods
    // =============================================

    @Test
    @DisplayName("TC-13: Get all leave requests")
    void testGetAllLeaves() {
        leaveService.applyLeave(new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 2), "Leave 1"));
        leaveService.applyLeave(new LeaveRequest("Mosa", "SICK",
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 1), "Leave 2"));

        List<LeaveRequest> all = leaveService.getAllLeaves();
        assertEquals(2, all.size(), "Should return 2 leave requests");
    }

    @Test
    @DisplayName("TC-14: Get pending leave requests only")
    void testGetPendingLeaves() {
        LeaveRequest l1 = leaveService.applyLeave(new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 2), "Leave 1"));
        leaveService.applyLeave(new LeaveRequest("Mosa", "SICK",
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 1), "Leave 2"));
        leaveService.approveLeave(l1.getId());

        List<LeaveRequest> pending = leaveService.getPendingLeaves();
        assertEquals(1, pending.size(), "Should return only 1 pending request");
        assertEquals("PENDING", pending.get(0).getStatus());
    }

    // =============================================
    // TEST: Leave Days Calculation
    // =============================================

    @Test
    @DisplayName("TC-15: Calculate leave days correctly (single day)")
    void testLeaveDaysSingleDay() {
        LeaveRequest leave = new LeaveRequest("Mosa", "SICK",
                LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 10), "One day");
        assertEquals(1, leave.getLeaveDays(), "Same start and end = 1 day");
    }

    @Test
    @DisplayName("TC-16: Calculate leave days correctly (multiple days)")
    void testLeaveDaysMultipleDays() {
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 5), "Five days");
        assertEquals(5, leave.getLeaveDays(), "March 1-5 inclusive = 5 days");
    }
}
