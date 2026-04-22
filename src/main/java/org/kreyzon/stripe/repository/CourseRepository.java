package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}