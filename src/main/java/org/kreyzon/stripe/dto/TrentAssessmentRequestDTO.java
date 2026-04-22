package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrentAssessmentRequestDTO {

    private Long batchId;
    private String moduleName;
    private String description;
    private String url;
}
