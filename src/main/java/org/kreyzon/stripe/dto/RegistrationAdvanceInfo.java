package org.kreyzon.stripe.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationAdvanceInfo {
    private Long id;
    private String name;
    private String sureName;
    private String sessionId;
    private String sessionIdDate;
    private String addressHome;
    private String sessionInvoiceNo;
    private String date;
    private String email;
    private Long amount;

}
