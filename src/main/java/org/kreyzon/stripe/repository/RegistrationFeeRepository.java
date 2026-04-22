package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.RegistrationFee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface RegistrationFeeRepository extends JpaRepository<RegistrationFee, Long> {
        Optional<RegistrationFee> findTopByOrderByIdDesc();
    }

