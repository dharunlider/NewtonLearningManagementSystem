package org.kreyzon.stripe.dto;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IntakeDetailDTO {

    private String intakeId;
    private Long batchId;
    private String course;
    private String type;
    private List<String> trainers;
    private List<String> assessors;
    private List<?> moduleDetails; // use your ModuleDetails type if available
    private int currentModule;
    private int lessonsPerWeek;
    private boolean assignment;


}