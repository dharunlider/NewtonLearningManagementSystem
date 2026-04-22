package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.Manage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

public interface ManageRepository extends JpaRepository<Manage, Long> {

    @Query("SELECT m FROM Manage m WHERE m.batch_id = :batchId")
    List<Manage> findByBatchId(Long batchId);

    @Modifying
    @Transactional
    @Query("UPDATE Manage m SET m.certificate = :certificate WHERE m.batch_id = :batchId")
    void updateCertificateByBatchId(Long batchId, boolean certificate);

    @Query("SELECT m FROM Manage m WHERE m.batch_id = :batchId AND m.sId = :sId")
    Optional<Manage> findByBatchIdAndSId(Long batchId, String sId);

    Manage findByNric(String nric);
}
