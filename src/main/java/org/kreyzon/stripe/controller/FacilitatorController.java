package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.Facilitator;
import org.kreyzon.stripe.entity.IntakeDetails;
import org.kreyzon.stripe.entity.ScheduleDateDetails;
import org.kreyzon.stripe.exception.VenueNotFoundException;
import org.kreyzon.stripe.repository.FacilitatorRepository;
import org.kreyzon.stripe.repository.IntakeDetailsRepository;
import org.kreyzon.stripe.repository.UserRepository;
import org.kreyzon.stripe.service.FacilitatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "https://impulz-lms.com")
public class FacilitatorController {
    @Autowired
    private FacilitatorService facilitatorService;

    @PostMapping({"/facilitator"})
    public Facilitator createFacilitator(@RequestBody Facilitator newFacilitator) {
        return facilitatorService.createFacilitator(newFacilitator);
    }

    @GetMapping({"/facilitators"})

    public List<Facilitator> getAllFacilitators() {
        return facilitatorService.getAllFacilitators();
    }

    @GetMapping({"/facilitator/{id}"})
    public Facilitator getFacilitatorById(@PathVariable Long id) {
        return facilitatorService.getFacilitatorById(id);
    }

    @PutMapping({"/facilitator/{id}"})
    public Facilitator updateFacilitator(@PathVariable Long id, @RequestBody Facilitator newFacilitator) {
        return facilitatorService.updateFacilitator(id, newFacilitator);
    }

    @DeleteMapping("/facilitator/{id}")
    public String deleteFacilitator(@PathVariable Long id) {
        return facilitatorService.deleteFacilitator(id);
    }

    @GetMapping("/facilitator/count")
    public Long getFacilitatorCount() {
        return facilitatorService.getFacilitatorCount();
    }
}
