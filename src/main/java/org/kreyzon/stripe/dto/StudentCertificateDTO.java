package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentCertificateDTO {
    private Long registrationId;
    private String studentName;

    public StudentCertificateDTO(Long registrationId, String studentName) {
        this.registrationId = registrationId;
        this.studentName = studentName;
    }
}
