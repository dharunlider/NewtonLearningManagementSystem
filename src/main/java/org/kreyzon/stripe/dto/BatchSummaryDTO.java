package org.kreyzon.stripe.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.entity.Day;
import org.kreyzon.stripe.entity.ModuleDetails;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class BatchSummaryDTO {
    private Long id;
    private String type;
    private String course;
    private String batchcode;
    private String venue;
    private List<ModuleDetails> moduleDetails;
    private int currentModule;
    private List<String> intakeIds;
    private long activeStudentCount;
    private LocalDate startDate;
    private List<Day> days;
    private boolean status;
    private LocalDate intakeStartDate;
    private int weekPerModule;
    private boolean isProject;
}