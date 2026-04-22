package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter@Setter
public class ModuleDetailsWithDates {
    private Long id;
    private String moduleName;
    private LocalDate startDate;
    private LocalDate endDate;

    public ModuleDetailsWithDates(Long id, String moduleName, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.moduleName = moduleName;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // getters and setters
}

