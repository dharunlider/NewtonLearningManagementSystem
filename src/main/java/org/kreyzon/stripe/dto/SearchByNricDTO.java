package org.kreyzon.stripe.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
//@AllArgsConstructor
public class SearchByNricDTO {
    private String name;
    private String nric;
    private String course;
    private double remainingCourseFee;
    private double remainingRegistrationFee;
    private String status;
    private String studentIds;
    private String email;

    public SearchByNricDTO(String name, String nric, String course,
                           double remainingCourseFee, double remainingRegistrationFee, String status, String studentIds, String email) {
        this.name = name;
        this.nric = nric;
        this.course = course;
        this.remainingCourseFee = remainingCourseFee;
        this.remainingRegistrationFee = remainingRegistrationFee;
        this.status = status;
        this.studentIds = studentIds;
        this.email = email;
    }

    // Getters and Setters
}

