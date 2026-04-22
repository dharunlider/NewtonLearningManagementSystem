package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Getter
@Setter
public class InvoiceSequence {

//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(unique = true, nullable = false)
//    private String feestype; // "Registration fee" or "Course fee"
//
//    @Column(nullable = false)
//    private int sequence; // Sequence number

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private int sequence; // Common sequence number for all invoices


//    @Column(unique = true, nullable = false)
    private String feestype;  // Stores "Registration Fee", "Course Fee", etc.
}


