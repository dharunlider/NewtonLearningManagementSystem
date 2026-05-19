package org.kreyzon.stripe.controller;

import lombok.RequiredArgsConstructor;
import org.kreyzon.stripe.entity.Alumni;
import org.kreyzon.stripe.repository.AlumniRepository;
import org.kreyzon.stripe.service.AlumniService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alumni")
@RequiredArgsConstructor
public class AlumniController {

    private final AlumniService alumniService;

    @Autowired
    private AlumniRepository alumniRepository;

//    @PostMapping("/{id}/movetoalumni")
//    public ResponseEntity<String> moveStudentToAlumni(@PathVariable Long id, @RequestParam String reason) {
//        alumniService.moveToAlumni(id, reason);
//        return ResponseEntity.ok("Student moved to alumni successfully.");
//    }

//    @Scheduled(cron = "0 50 16 * * ?") // This will run every day at 5:47 PM
    @PostMapping("movetoalumnis")
    public void checkAndMoveExpiredStudents() {
        alumniService.moveExpiredStudentsToAlumni();
    }


//    // Endpoint to fetch an alumni by NRIC
//    @GetMapping("/nric/{nric}")
//    public ResponseEntity<Alumni> getAlumniByNric(@PathVariable String nric) {
//        Alumni alumni = alumniService.getAlumniByNric(nric);
//        return ResponseEntity.ok(alumni);
//    }

    @GetMapping
    public List<Alumni> getAllAlumni() {
        return alumniRepository.findAll(); // Fetch all alumni records from the database
    }
}
