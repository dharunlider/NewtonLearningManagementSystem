package org.kreyzon.stripe.dto;

import org.kreyzon.stripe.entity.IntakeDetails;

import java.util.List;

public class MergedIntakeDTO {
    private String intakeId;
    private IntakeDetails intakeDetails; // Intake details for the intakeId
    private List<RegistrationAdvanceIntakeDTO> registrationAdvances; // List of registration advances

    public MergedIntakeDTO(String intakeId, IntakeDetails intakeDetails, List<RegistrationAdvanceIntakeDTO> registrationAdvances) {
        this.intakeId = intakeId;
        this.intakeDetails = intakeDetails;
        this.registrationAdvances = registrationAdvances;
    }

    // Getters and Setters
    public String getIntakeId() {
        return intakeId;
    }

    public void setIntakeId(String intakeId) {
        this.intakeId = intakeId;
    }

    public IntakeDetails getIntakeDetails() {
        return intakeDetails;
    }

    public void setIntakeDetails(IntakeDetails intakeDetails) {
        this.intakeDetails = intakeDetails;
    }

    public List<RegistrationAdvanceIntakeDTO> getRegistrationAdvances() {
        return registrationAdvances;
    }

    public void setRegistrationAdvances(List<RegistrationAdvanceIntakeDTO> registrationAdvances) {
        this.registrationAdvances = registrationAdvances;
    }
}
