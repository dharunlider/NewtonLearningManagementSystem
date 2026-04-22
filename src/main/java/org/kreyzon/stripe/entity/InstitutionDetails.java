package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;


@Getter
@Setter
@Embeddable
public class InstitutionDetails {
    private String institution;
//    private String year;
    private String qualificationsAchieved;
    private int fromYear;
    private int toYear;
    private String country;
    private boolean highest;
    private String language;
}
