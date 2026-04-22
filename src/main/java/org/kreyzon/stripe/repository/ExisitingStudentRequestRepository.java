package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.ExisitingStudentRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExisitingStudentRequestRepository extends JpaRepository<ExisitingStudentRequest, Long> {

    long countByStatus(String status);
}

