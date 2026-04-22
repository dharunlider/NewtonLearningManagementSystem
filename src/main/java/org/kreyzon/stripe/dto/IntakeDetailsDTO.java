package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class IntakeDetailsDTO {

    private String intakeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long batchId;
    private Long Id;
}
