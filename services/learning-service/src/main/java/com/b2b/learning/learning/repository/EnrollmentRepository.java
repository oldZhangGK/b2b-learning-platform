package com.b2b.learning.learning.repository;

import com.b2b.learning.learning.domain.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByCourseId(Long courseId);
    List<Enrollment> findByAccountId(Long accountId);
    Optional<Enrollment> findByCourseIdAndAccountId(Long courseId, Long accountId);
    boolean existsByCourseIdAndAccountId(Long courseId, Long accountId);
}
