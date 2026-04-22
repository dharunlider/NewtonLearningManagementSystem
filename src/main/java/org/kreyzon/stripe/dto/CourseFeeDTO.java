package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CourseFeeDTO {
    private String invoiceNumber;
    private LocalDateTime date;
    private String studentName;
    private String feestype;
    private String finNric;
    private String course;
    private String description;
    private Double amount;
    private Double discount;
    private Double registrationFeebalance; // Add this field
    private Double courseFeebalance;
    private String status;

}
