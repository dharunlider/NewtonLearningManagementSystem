package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.entity.ScheduleDateDetails;

import java.util.List;

@Getter
@Setter
public class IntakeDetailsResponse {
    private String intakeId;
    private Long batchId;
    private String course;
    private String type;
    private List<String> assessors;
    private List<String> trainers;
    private List<ScheduleDateDetails> scheduleDateDetails;
    private List<ModuleDetailsWithDates> moduleDetails;
    private int currentModule;
    private int lessonsPerWeek;
    private boolean assignment;

    // constructors, getters, setters
}

