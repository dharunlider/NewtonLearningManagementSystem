package org.kreyzon.stripe.service;

import org.kreyzon.stripe.entity.Facilitator;
import org.kreyzon.stripe.entity.IntakeDetails;
import org.kreyzon.stripe.entity.ScheduleDateDetails;
import org.kreyzon.stripe.exception.VenueNotFoundException;
import org.kreyzon.stripe.repository.FacilitatorRepository;
import org.kreyzon.stripe.repository.IntakeDetailsRepository;
import org.kreyzon.stripe.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FacilitatorService {
    @Autowired
    private FacilitatorRepository facilitatorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private IntakeDetailsRepository intakeDetailsRepository;

    public Facilitator createFacilitator(Facilitator newFacilitator) {
        return facilitatorRepository.save(newFacilitator);
    }

    public List<Facilitator> getAllFacilitators() {
        return facilitatorRepository.findAll();
    }

    public Facilitator getFacilitatorById(Long id) {
        return facilitatorRepository.findById(id).orElseThrow(() -> new VenueNotFoundException(id));
    }

    public Facilitator updateFacilitator(Long id, Facilitator newFacilitator) {
        return facilitatorRepository.findById(id).map(facilitator -> {

            String oldFacilitatorEmail = facilitator.getEmail();
            Long facilitatorId = facilitator.getId();
            String oldFacilitatorName = facilitator.getName();

            // Update facilitator details
            facilitator.setSalutation(newFacilitator.getSalutation());
            facilitator.setNric(newFacilitator.getNric());
            facilitator.setEmail(newFacilitator.getEmail());
            facilitator.setPhone(newFacilitator.getPhone());
            facilitator.setEducational_level(newFacilitator.getEducational_level());
            facilitator.setQualification(newFacilitator.getQualification());
            facilitator.setDomain(newFacilitator.getDomain());
            facilitator.setGender(newFacilitator.getGender());
            facilitator.setPassword(newFacilitator.getPassword());
            facilitator.setName(newFacilitator.getName());
            facilitator.setUsertype(newFacilitator.getUsertype());

            // Save updated facilitator
            Facilitator updatedFacilitator = facilitatorRepository.save(facilitator);

            // Update User password by email
            userRepository.findByEmail(oldFacilitatorEmail)
                    .ifPresentOrElse(user -> {
                        String encodedPassword = passwordEncoder.encode(newFacilitator.getPassword());
                        user.setName(updatedFacilitator.getName());
                        user.setEmail(updatedFacilitator.getEmail());
                        user.setPassword(encodedPassword); // Set the encoded password
                        userRepository.save(user); // Save the user with the new password
                    }, () -> {
                        System.out.println("User not found for email: " + updatedFacilitator.getEmail());
                    });

            // Update assessor/trainer names in IntakeDetails and ScheduleDateDetails
            List<IntakeDetails> allIntakeDetails = intakeDetailsRepository.findAll();
            for (IntakeDetails intake : allIntakeDetails) {
                // Update assessor names
                for (int i = 0; i < intake.getAssessors().size(); i++) {
                    String assessor = intake.getAssessors().get(i);
                    if (assessor.contains("(" + facilitatorId + ")")) {
                        intake.getAssessors().set(i, newFacilitator.getName() + "(" + facilitatorId + ")");
                    }
                }

                // Update trainer names
                for (int i = 0; i < intake.getTrainers().size(); i++) {
                    String trainer = intake.getTrainers().get(i);
                    if (trainer.contains("(" + facilitatorId + ")")) {
                        intake.getTrainers().set(i, newFacilitator.getName() + "(" + facilitatorId + ")");
                    }
                }

                // Update trainer name in ScheduleDateDetails
                for (ScheduleDateDetails schedule : intake.getScheduleDateDetails()) {
                    String trainer = schedule.getTrainer();
                    if (trainer != null && trainer.contains(oldFacilitatorName + "(" + facilitatorId + ")")) {
                        schedule.setTrainer(newFacilitator.getName() + "(" + facilitatorId + ")");
                    }
                }

                // Save updated IntakeDetails
                intakeDetailsRepository.save(intake);
            }

            return updatedFacilitator;

        }).orElseThrow(() -> new VenueNotFoundException(id));
    }

    public String deleteFacilitator(Long id) {
        return facilitatorRepository.findById(id).map(facilitator -> {
            // Delete the facilitator
            facilitatorRepository.deleteById(id);

            // Delete the corresponding user by email
            userRepository.findByEmail(facilitator.getEmail()).ifPresent(user -> {
                userRepository.delete(user);
            });

            return "Facilitator with id " + id + " has been deleted successfully.";
        }).orElseThrow(() -> new VenueNotFoundException(id));
    }

    public Long getFacilitatorCount() {
        return facilitatorRepository.count();
    }
}
