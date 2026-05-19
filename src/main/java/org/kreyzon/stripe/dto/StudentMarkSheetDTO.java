package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.entity.MarkSheet;

import java.util.List;

@Getter
@Setter
public class StudentMarkSheetDTO {
    private Long studentId;
    private Long registrationId;
    private String studentName;
    private List<MarkSheet> markSheets;

    public StudentMarkSheetDTO(Long studentId, Long registrationId, String studentName, List<MarkSheet> markSheets) {
        this.studentId = studentId;
        this.registrationId = registrationId;
        this.studentName = studentName;
        this.markSheets = markSheets;
    }
}
