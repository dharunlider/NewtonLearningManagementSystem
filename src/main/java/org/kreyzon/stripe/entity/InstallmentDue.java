package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Embeddable;
import java.time.LocalDate;

@Embeddable
@Getter
@Setter
public class InstallmentDue {

    private int installmentNo;
    private LocalDate dateDue;
    private Long amount;



}
