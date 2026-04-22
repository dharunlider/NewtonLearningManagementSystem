package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Embeddable;

@Embeddable
@Getter
@Setter
public class EmergencyContact {
    private String name;
    private String number;
    private String relationship;
    private String othersRelationship;

}
