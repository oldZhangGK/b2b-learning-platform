package com.b2b.learning.learning.repository;

import com.b2b.learning.learning.domain.Video;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findByCourseIdOrderByPosition(Long courseId);
    List<Video> findByCourseIdAndStatus(Long courseId, Video.Status status);
}
