package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.InvoiceSequence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceSequenceRepository extends JpaRepository<InvoiceSequence, Long> {
    Optional<InvoiceSequence> findByFeestype(String feestype);
}
