package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.StudentIdSequence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentIdSequenceRepository extends JpaRepository<StudentIdSequence, String> {
}

