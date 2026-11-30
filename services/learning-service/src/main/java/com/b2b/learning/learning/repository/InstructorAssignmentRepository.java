package com.b2b.learning.learning.repository;

import com.b2b.learning.learning.domain.InstructorAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstructorAssignmentRepository extends JpaRepository<InstructorAssignment, Long> {
    List<InstructorAssignment> findByCourseId(Long courseId);
    List<InstructorAssignment> findByAccountId(Long accountId);
    boolean existsByCourseIdAndAccountId(Long courseId, Long accountId);
}
