package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findById(Long id);

    Long countByStatus(String status);
    Optional<Student> findByNric(String nric);

    boolean existsByNricOrEmail(String nric, String email);

}
