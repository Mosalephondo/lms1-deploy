package com.lms1.controller;

import com.lms1.model.LeaveRequest;
import com.lms1.service.LeaveService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API Controller for Leave Management.
 * Base URL: /api/leaves
 */
@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService service;

    public LeaveController(LeaveService service) {
        this.service = service;
    }

    // Feature 1: Apply for leave
    @PostMapping
    public ResponseEntity<?> applyLeave(@RequestBody LeaveRequest leave) {
        try {
            LeaveRequest saved = service.applyLeave(leave);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException | java.util.NoSuchElementException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Feature 2: Approve leave
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveLeave(@PathVariable Long id) {
        try {
            LeaveRequest approved = service.approveLeave(id);
            return ResponseEntity.ok(approved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Feature 2: Reject leave
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectLeave(@PathVariable Long id) {
        try {
            LeaveRequest rejected = service.rejectLeave(id);
            return ResponseEntity.ok(rejected);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get all leaves
    @GetMapping
    public List<LeaveRequest> getAll() {
        return service.getAllLeaves();
    }

    // Get pending leaves only
    @GetMapping("/pending")
    public List<LeaveRequest> getPending() {
        return service.getPendingLeaves();
    }
}
