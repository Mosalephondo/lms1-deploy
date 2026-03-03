package com.lms1.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Employee name is required")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Department is required")
    private String department;

    @Min(value = 0, message = "Leave balance cannot be negative")
    private int annualLeaveBalance = 21;  // Default 21 days per year

    @Min(value = 0, message = "Sick leave balance cannot be negative")
    private int sickLeaveBalance = 10;    // Default 10 days per year

    // === Constructors ===

    public Employee() {}

    public Employee(String name, String department) {
        this.name = name;
        this.department = department;
        this.annualLeaveBalance = 21;
        this.sickLeaveBalance = 10;
    }

    public Employee(String name, String department, int annualLeaveBalance, int sickLeaveBalance) {
        this.name = name;
        this.department = department;
        this.annualLeaveBalance = annualLeaveBalance;
        this.sickLeaveBalance = sickLeaveBalance;
    }

    // === Getters and Setters ===

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getAnnualLeaveBalance() {
        return annualLeaveBalance;
    }

    public void setAnnualLeaveBalance(int annualLeaveBalance) {
        this.annualLeaveBalance = annualLeaveBalance;
    }

    public int getSickLeaveBalance() {
        return sickLeaveBalance;
    }

    public void setSickLeaveBalance(int sickLeaveBalance) {
        this.sickLeaveBalance = sickLeaveBalance;
    }

    /**
     * Returns the leave balance for the given leave type.
     */
    public int getLeaveBalance(String leaveType) {
        if ("ANNUAL".equalsIgnoreCase(leaveType)) {
            return this.annualLeaveBalance;
        } else if ("SICK".equalsIgnoreCase(leaveType)) {
            return this.sickLeaveBalance;
        }
        return 0;
    }

    /**
     * Deducts leave days from the appropriate balance.
     * Returns true if deduction was successful, false if insufficient balance.
     */
    public boolean deductLeave(String leaveType, int days) {
        if (days <= 0) {
            return false;
        }
        if ("ANNUAL".equalsIgnoreCase(leaveType)) {
            if (this.annualLeaveBalance >= days) {
                this.annualLeaveBalance -= days;
                return true;
            }
        } else if ("SICK".equalsIgnoreCase(leaveType)) {
            if (this.sickLeaveBalance >= days) {
                this.sickLeaveBalance -= days;
                return true;
            }
        }
        return false;
    }

    /**
     * Restores leave days to the appropriate balance (used when leave is rejected/cancelled).
     */
    public void restoreLeave(String leaveType, int days) {
        if ("ANNUAL".equalsIgnoreCase(leaveType)) {
            this.annualLeaveBalance += days;
        } else if ("SICK".equalsIgnoreCase(leaveType)) {
            this.sickLeaveBalance += days;
        }
    }
}
