package com.b2b.learning.learning.web;

import com.b2b.learning.learning.domain.Course;
import com.b2b.learning.learning.dto.CreateCourseRequest;
import com.b2b.learning.learning.repository.CourseRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    // Full role-filtered query (enrolled only / assigned only) is Sprint 2.
    // For now returns all published courses to any authenticated caller.
    @GetMapping
    public List<Course> list() {
        return courseRepository.findByPublished(true);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Course create(@RequestBody @Valid CreateCourseRequest req, Authentication auth) {
        Course course = new Course();
        course.setTitle(req.title());
        course.setDescription(req.description());
        course.setPublished(false);
        // createdBy will carry account ID once JWT includes that claim (Sprint 2).
        // For now, use a sentinel so the NOT NULL constraint is satisfied.
        course.setCreatedBy(0L);
        return courseRepository.save(course);
    }
}
