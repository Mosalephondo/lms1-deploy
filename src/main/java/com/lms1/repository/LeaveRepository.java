package com.lms1.repository;

import com.lms1.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LeaveRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByEmployeeName(String employeeName);
    List<LeaveRequest> findByStatus(String status);
}
