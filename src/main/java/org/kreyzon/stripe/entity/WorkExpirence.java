package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Embeddable;

@Getter
@Setter
@Embeddable
public class WorkExpirence {
    private String name;
    private String position;
    private int fromYear;
    private int toYear;
    private String country;
    private String natureOfPosition;
}