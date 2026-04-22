package org.kreyzon.stripe.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@Getter
@Setter
public class ModuleResult {
    private int currentModule;

    private boolean isCalculated;

    private LocalDate intakeStartDate;


}
