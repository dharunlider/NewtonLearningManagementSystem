package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Embeddable;
import java.time.LocalDate;

@Embeddable
@Getter
@Setter
public class ProjectSchedule {
    private LocalDate startDate;
    private LocalDate endDate;
    private String projectCode;
}
