package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.UploadCurriculum;
import org.kreyzon.stripe.exception.VenueNotFoundException;
import org.kreyzon.stripe.repository.UploadCurriculumRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Service
@RestController
@CrossOrigin(origins = "https://impulz-lms.com")
public class UploadCurriculumController {
    @Autowired
    private UploadCurriculumRepository uploadCurriculumRepository;

    @PostMapping("/uploadcurriculum")
    public ResponseEntity<UploadCurriculum> newUploadCurriculum(@RequestBody UploadCurriculum newUploadCurriculum) {
        UploadCurriculum uploadCurriculum =(UploadCurriculum)this.uploadCurriculumRepository.save(newUploadCurriculum);
        return ResponseEntity.status(HttpStatus.CREATED).body(uploadCurriculum);
    }

    @GetMapping("/uploadcurriculums")
    public ResponseEntity<List<UploadCurriculum>> getallUploadCurriculum(){
        List<UploadCurriculum> uploadCurriculum = this.uploadCurriculumRepository.findAll();
        return ResponseEntity.ok(uploadCurriculum);
    }

    @GetMapping("/uploadcurriculum/{id}")
    public ResponseEntity<UploadCurriculum> getUploadCurriculumById (@PathVariable Long id){
        UploadCurriculum uploadCurriculum = (UploadCurriculum)this.uploadCurriculumRepository.findById(id).orElseThrow(()->{
            return new VenueNotFoundException(id);
        });
        return ResponseEntity.ok(uploadCurriculum);
    }

//    @PutMapping("/uploadcurriculum/{id}")
//    public ResponseEntity<UploadCurriculum> updateUploadCurriculum(@RequestBody UploadCurriculum newUploadCurriculum, @PathVariable Long id){
//        UploadCurriculum uploadCurriculum = (UploadCurriculum)this.uploadCurriculumRepository.findById(id).map((existingUploadCurriculum)->{
//            existingUploadCurriculum.setSectionName(newUploadCurriculum.getSectionName());
//            existingUploadCurriculum.setSelectCurriculum(newUploadCurriculum.getSelectCurriculum());
//            existingUploadCurriculum.setFor_access(newUploadCurriculum.getFor_access());
//            existingUploadCurriculum.setType(newUploadCurriculum.getType());
//            existingUploadCurriculum.setPublicReview(newUploadCurriculum.isPublicReview());
//            existingUploadCurriculum.setFileUrl(newUploadCurriculum.getFileUrl());
//            existingUploadCurriculum.setCurriculum_id(newUploadCurriculum.getCurriculum_id());
////            existingUploadCurriculum.setCourse_id(newUploadCurriculum.getCourse_id());
//            existingUploadCurriculum.setBatch_id(newUploadCurriculum.getBatch_id());
//            return (UploadCurriculum)this.uploadCurriculumRepository.save(existingUploadCurriculum);
//        }).orElseThrow(()->{
//            return new VenueNotFoundException(id);
//        });
//        return ResponseEntity.ok(uploadCurriculum);
//    }
@PutMapping("/uploadcurriculum/{id}")
public ResponseEntity<UploadCurriculum> updateUploadCurriculum(@RequestBody UploadCurriculum newUploadCurriculum, @PathVariable Long id){
    UploadCurriculum uploadCurriculum = (UploadCurriculum)this.uploadCurriculumRepository.findById(id).map((existingUploadCurriculum)->{
        existingUploadCurriculum.setSectionName(newUploadCurriculum.getSectionName());
        existingUploadCurriculum.setSelectCurriculum(newUploadCurriculum.getSelectCurriculum());
        existingUploadCurriculum.setFor_access(newUploadCurriculum.getFor_access());
        existingUploadCurriculum.setType(newUploadCurriculum.getType());
        existingUploadCurriculum.setPublicReview(newUploadCurriculum.isPublicReview());
        existingUploadCurriculum.setFileUrl(newUploadCurriculum.getFileUrl());
//            existingUploadCurriculum.setCurriculum_id(newUploadCurriculum.getCurriculum_id());
////            existingUploadCurriculum.setCourse_id(newUploadCurriculum.getCourse_id());
//            existingUploadCurriculum.setBatch_id(newUploadCurriculum.getBatch_id());
        return (UploadCurriculum)this.uploadCurriculumRepository.save(existingUploadCurriculum);
    }).orElseThrow(()->{
        return new VenueNotFoundException(id);
    });
    return ResponseEntity.ok(uploadCurriculum);
}

    @DeleteMapping("/uploadcurriculum/{id}")
    public ResponseEntity<String> deleteUploadCurriculum(@PathVariable Long id){
        if(!this.uploadCurriculumRepository.existsById(id)){
            throw new VenueNotFoundException(id);
        } else {
            this.uploadCurriculumRepository.deleteById(id);
            return ResponseEntity.ok("upload curriculum with ID "+id+ " has been deleted successfully.");
        }
    }
}
