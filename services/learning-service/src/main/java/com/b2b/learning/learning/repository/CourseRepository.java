package com.b2b.learning.learning.repository;

import com.b2b.learning.learning.domain.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByPublished(boolean published);
    List<Course> findByCreatedBy(Long accountId);
}
