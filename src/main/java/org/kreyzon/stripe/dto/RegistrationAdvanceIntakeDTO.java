package org.kreyzon.stripe.dto;

public class RegistrationAdvanceIntakeDTO {
    private Long registrationAdvanceId;
    private String intakeId;

    public RegistrationAdvanceIntakeDTO(Long registrationAdvanceId, String intakeId) {
        this.registrationAdvanceId = registrationAdvanceId;
        this.intakeId = intakeId;
    }

    // Getters and setters
    public Long getRegistrationAdvanceId() {
        return registrationAdvanceId;
    }

    public void setRegistrationAdvanceId(Long registrationAdvanceId) {
        this.registrationAdvanceId = registrationAdvanceId;
    }

    public String getIntakeId() {
        return intakeId;
    }

    public void setIntakeId(String intakeId) {
        this.intakeId = intakeId;
    }
}