package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.Alumni;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlumniRepository extends JpaRepository<Alumni, Long> {
    // Add custom query methods if needed
    Optional<Alumni> findByNric(String nric);
    Optional<Alumni> findByEmail(String email);
    
}

