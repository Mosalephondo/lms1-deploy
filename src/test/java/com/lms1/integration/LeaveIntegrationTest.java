package com.lms1.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms1.model.Employee;
import com.lms1.model.LeaveRequest;
import com.lms1.repository.EmployeeRepository;
import com.lms1.repository.LeaveRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration Tests - Testing REST API endpoints (Database + UI/API layer).
 */
@SpringBootTest
@AutoConfigureMockMvc
class LeaveIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @BeforeEach
    void setUp() {
        leaveRepository.deleteAll();
        employeeRepository.deleteAll();
        employeeRepository.save(new Employee("Mosa", "Engineering", 21, 10));
        employeeRepository.save(new Employee("Thabo", "HR", 21, 10));
    }

    // =============================================
    // INTEGRATION TEST: Employee API
    // =============================================

    @Test
    @DisplayName("IT-01: GET /api/employees returns all employees")
    void testGetAllEmployees() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Mosa")))
                .andExpect(jsonPath("$[1].name", is("Thabo")));
    }

    @Test
    @DisplayName("IT-02: POST /api/employees creates a new employee")
    void testCreateEmployee() throws Exception {
        Employee emp = new Employee("Lerato", "Finance");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Lerato")))
                .andExpect(jsonPath("$.annualLeaveBalance", is(21)));
    }

    // =============================================
    // INTEGRATION TEST: Leave Application API
    // =============================================

    @Test
    @DisplayName("IT-03: POST /api/leaves applies for leave successfully")
    void testApplyLeaveAPI() throws Exception {
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 12), "Vacation");

        mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(leave)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.employeeName", is("Mosa")))
                .andExpect(jsonPath("$.leaveDays", is(3)));
    }

    @Test
    @DisplayName("IT-04: POST /api/leaves returns error for invalid dates")
    void testApplyLeaveInvalidDatesAPI() throws Exception {
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 3, 15), LocalDate.of(2026, 3, 10), "Invalid");

        mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(leave)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("End date cannot be before start date")));
    }

    @Test
    @DisplayName("IT-05: GET /api/leaves returns all leave requests")
    void testGetAllLeavesAPI() throws Exception {
        // First create a leave
        LeaveRequest leave = new LeaveRequest("Mosa", "SICK",
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 2), "Flu");

        mockMvc.perform(post("/api/leaves")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(leave)));

        mockMvc.perform(get("/api/leaves"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    // =============================================
    // INTEGRATION TEST: Leave Approval Workflow API
    // =============================================

    @Test
    @DisplayName("IT-06: PUT /api/leaves/{id}/approve approves leave and deducts balance")
    void testApproveLeaveAPI() throws Exception {
        // Apply for leave
        LeaveRequest leave = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 3), "Trip");

        MvcResult result = mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(leave)))
                .andExpect(status().isOk())
                .andReturn();

        Long leaveId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        // Approve it
        mockMvc.perform(put("/api/leaves/" + leaveId + "/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("APPROVED")));

        // Verify balance decreased (21 - 3 = 18)
        Employee mosa = employeeRepository.findByName("Mosa").orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(18, mosa.getAnnualLeaveBalance());
    }

    @Test
    @DisplayName("IT-07: PUT /api/leaves/{id}/reject rejects leave without changing balance")
    void testRejectLeaveAPI() throws Exception {
        LeaveRequest leave = new LeaveRequest("Thabo", "ANNUAL",
                LocalDate.of(2026, 5, 5), LocalDate.of(2026, 5, 7), "Holiday");

        MvcResult result = mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(leave)))
                .andExpect(status().isOk())
                .andReturn();

        Long leaveId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        // Reject it
        mockMvc.perform(put("/api/leaves/" + leaveId + "/reject"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("REJECTED")));

        // Verify balance unchanged (still 21)
        Employee thabo = employeeRepository.findByName("Thabo").orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(21, thabo.getAnnualLeaveBalance());
    }

    @Test
    @DisplayName("IT-08: GET /api/leaves/pending returns only pending requests")
    void testGetPendingLeavesAPI() throws Exception {
        // Create and approve one leave
        LeaveRequest leave1 = new LeaveRequest("Mosa", "ANNUAL",
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 2), "L1");
        MvcResult r1 = mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(leave1)))
                .andReturn();
        Long id1 = objectMapper.readTree(r1.getResponse().getContentAsString()).get("id").asLong();
        mockMvc.perform(put("/api/leaves/" + id1 + "/approve"));

        // Create a pending leave
        LeaveRequest leave2 = new LeaveRequest("Thabo", "SICK",
                LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 5), "L2");
        mockMvc.perform(post("/api/leaves")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(leave2)));

        // Only the second should be pending
        mockMvc.perform(get("/api/leaves/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].employeeName", is("Thabo")));
    }

    // =============================================
    // INTEGRATION TEST: Leave Balance API
    // =============================================

    @Test
    @DisplayName("IT-09: GET /api/employees/{id}/balance/{type} returns correct balance")
    void testGetLeaveBalanceAPI() throws Exception {
        Employee mosa = employeeRepository.findByName("Mosa").orElseThrow();

        mockMvc.perform(get("/api/employees/" + mosa.getId() + "/balance/ANNUAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(21)))
                .andExpect(jsonPath("$.leaveType", is("ANNUAL")));
    }
}
