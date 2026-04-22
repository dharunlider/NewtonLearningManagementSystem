package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.Manage;
import org.kreyzon.stripe.entity.Student;
import org.kreyzon.stripe.exception.VenueNotFoundException;
import org.kreyzon.stripe.repository.ManageRepository;
import org.kreyzon.stripe.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "https://impulz-lms.com")
public class ManageController {
    @Autowired
    private ManageRepository manageRepository;

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    public ManageController(ManageRepository manageRepository) {
        this.manageRepository = manageRepository;
    }

    @PostMapping({"/manage"})
    public Manage newManage(@RequestBody Manage newManage) {
        return (Manage)this.manageRepository.save(newManage);
    }



    @GetMapping({"/manages"})
    public List<Manage> getAllManage() {
        return this.manageRepository.findAll();
    }

    @GetMapping({"/manage/{id}"})
    public Manage getManageById(@PathVariable Long id) {
        return (Manage)this.manageRepository.findById(id).orElseThrow(() -> {
            return new VenueNotFoundException(id);
        });
    }

    @PutMapping({"/manage/{id}"})
    public Manage updateManage(@RequestBody Manage newManage, @PathVariable Long id) {
        return (Manage)this.manageRepository.findById(id).map((manage) -> {
            manage.setBatch_id(newManage.getBatch_id());
            manage.setsName(newManage.getsName());
            manage.setsEmail(newManage.getsEmail());
            manage.setsPhone(newManage.getsPhone());
            manage.setStatus(newManage.isStatus());
//            manage.setsNric()(newManage.setsNric());
//            manage.setsNric(newManage.getsNric());
            manage.setNric(newManage.getNric());
            manage.setRegistered(newManage.getRegistered());
            manage.setsId(newManage.getsId());
            return (Manage)this.manageRepository.save(manage);
        }).orElseThrow(() -> {
            return new VenueNotFoundException(id);
        });
    }

    @DeleteMapping({"/manage/{id}"})
    public String deleteManage(@PathVariable Long id) {
        if (!this.manageRepository.existsById(id)) {
            throw new VenueNotFoundException(id);
        } else {
            this.manageRepository.deleteById(id);
            return "Manage Student with id " + id + "has been deleted successfully.";
        }
    }

    @GetMapping("/manages/{batchId}")
    public List<Manage> getManageByBatchId(@PathVariable Long batchId) {
        return manageRepository.findByBatchId(batchId);
    }


    @PutMapping("/manage/certificate/{batchId}")
    @Transactional
    public String updateCertificateByBatchId(@PathVariable Long batchId, @RequestParam boolean certificate) {
        List<Manage> manages = manageRepository.findByBatchId(batchId);
        if (manages.isEmpty()) {
            return "No manages found for batch ID " + batchId;
        }
        for (Manage manage : manages) {
            manage.setCertificate(certificate);
            manageRepository.save(manage);

            // Parse sId to Long (if necessary) and update Student certificateStatus
            Optional<Manage> optionalManage = manageRepository.findByBatchIdAndSId(batchId, manage.getsId());
            optionalManage.ifPresent(m -> {
                Long studentId = Long.parseLong(m.getsId()); // Parse sId to Long
                Optional<Student> studentOptional = studentRepository.findById(studentId);
                studentOptional.ifPresent(student -> {
                    student.setCertificateStatus(certificate);
                    studentRepository.save(student);
                });
            });
        }
        return "Certificate status updated successfully for batch ID " + batchId;
    }


    @GetMapping("/manage/certificate")
    public String checkCertificate(@RequestParam Long batchId, @RequestParam String sId) {
        return manageRepository.findByBatchIdAndSId(batchId, sId)
                .map(manage -> "Certificate status for batch ID " + batchId + " and sId " + sId + " is " + manage.isCertificate())
                .orElse("No record found for batch ID " + batchId + " and sId " + sId);
    }

    @GetMapping("/manage/search")
    public ResponseEntity<Manage> searchBySNric(@RequestParam String nric) {
        Manage manage = manageRepository.findByNric(nric);
        if (manage != null) {
            return ResponseEntity.ok(manage); // Return 200 OK with the found Manage object
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null); // Return 404 if not found
        }
    }

}
