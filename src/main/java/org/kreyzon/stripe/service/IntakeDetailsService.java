package org.kreyzon.stripe.service;


import org.kreyzon.stripe.dto.IntakeDetailsDTO;
import org.kreyzon.stripe.dto.IntakeDetailsMapper;
import org.kreyzon.stripe.dto.IntakeDetailsResponse;
import org.kreyzon.stripe.dto.ModuleDetailsWithDates;
import org.kreyzon.stripe.entity.IntakeDetails;
import org.kreyzon.stripe.entity.ModuleDetails;
import org.kreyzon.stripe.entity.RegistrationAdvance;
import org.kreyzon.stripe.entity.ScheduleDate;
import org.kreyzon.stripe.repository.IntakeDetailsRepository;
import org.kreyzon.stripe.repository.RegistrationAdvanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class IntakeDetailsService {

    @Autowired
    private IntakeDetailsRepository intakeDetailsRepository;

    @Autowired
    private RegistrationAdvanceRepository registrationAdvanceRepository;

    public IntakeDetailsService(IntakeDetailsRepository intakeDetailsRepository) {
        this.intakeDetailsRepository = intakeDetailsRepository;
    }

    public List<IntakeDetails> getAllIntakeDetails() {
        return intakeDetailsRepository.findAll();
    }

    public List<IntakeDetailsResponse> getIntakeDetailsWithDatesByBatchId(Long batchId) {
        List<IntakeDetails> intakeDetailsList = intakeDetailsRepository.findByBatchId(batchId);
        if (intakeDetailsList.isEmpty()) {
            return Collections.emptyList();
        }

        List<IntakeDetailsResponse> responseList = new ArrayList<>();

        for (IntakeDetails intakeDetails : intakeDetailsList) {
            // Get registration data by intakeId
            List<RegistrationAdvance> registrations = registrationAdvanceRepository.findByIntakeId(intakeDetails.getIntakeId());
            List<ScheduleDate> scheduleDates = registrations.isEmpty() ? Collections.emptyList() : registrations.get(0).getScheduleDate();

            // Enrich module details
            List<ModuleDetailsWithDates> enrichedModules = new ArrayList<>();
            for (ModuleDetails module : intakeDetails.getModuleDetails()) {
                ScheduleDate matchedDate = scheduleDates.stream()
                        .filter(sd -> sd.getStartModulus() == module.getId())
                        .findFirst()
                        .orElse(null);

                enrichedModules.add(new ModuleDetailsWithDates(
                        module.getId(),
                        module.getModuleName(),
                        matchedDate != null ? matchedDate.getStartDate() : null,
                        matchedDate != null ? matchedDate.getEndDate() : null
                ));
            }

            // Build response object
            IntakeDetailsResponse response = new IntakeDetailsResponse();
            response.setIntakeId(intakeDetails.getIntakeId());
            response.setBatchId(intakeDetails.getBatchId());
            response.setCourse(intakeDetails.getCourse());
            response.setType(intakeDetails.getType());
            response.setAssessors(intakeDetails.getAssessors());
            response.setTrainers(intakeDetails.getTrainers());
            response.setScheduleDateDetails(intakeDetails.getScheduleDateDetails());
            response.setModuleDetails(enrichedModules);
            response.setCurrentModule(intakeDetails.getCurrentModule());
            response.setLessonsPerWeek(intakeDetails.getLessonsPerWeek());
            response.setAssignment(intakeDetails.isAssignment());

            responseList.add(response);
        }

        return responseList;
    }


    public IntakeDetails getIntakeDetailsByIntakeId(String intakeId) {
        return intakeDetailsRepository.findByIntakeId(intakeId)
                .orElseThrow(() -> new RuntimeException("Intake details not found for intakeId: " + intakeId));
    }

    public List<IntakeDetailsDTO> getIntakeDetailsByBatchIdBatchSummary(Long batchId) {
        List<IntakeDetails> intakeDetailsList = intakeDetailsRepository.findByBatchId(batchId);
        return intakeDetailsList.stream()
                .map(IntakeDetailsMapper::toDto)
                .collect(Collectors.toList());
    }

    public boolean deleteIntakeDetailsById(Long id) {
        if (intakeDetailsRepository.existsById(id)) {
            intakeDetailsRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
