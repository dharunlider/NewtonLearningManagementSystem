package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
public class RequestStudent {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    @ElementCollection
    private List<InstitutionDetails> institutionDetails;
    @ElementCollection
    private List<WorkExpirence> workExpirences;

    private String batch;
    private Long Batch_id;
    private String status;
    private String profileUrl;
    private String fullname;
    private String nric;
    private String email;
    private String phone;
    private String officephone;

    private String gender;
    private LocalDate dob;
    private String password;
    private String address;
    private String postalcode;
    private String race;
    private String course;
    private String citizenship;
    private String education;
    private String employmentstatus;
    private String salary;
    private String companyname;
    private String corporatecompanysponsored;
    private String designation;
    private String passport;
    private String passportExpiryDate;
    private String fatherName;
    private String brotherName;
    private String fatherPhoneNo;
    private String brotherPhoneNo;
    private String religion;
    private String currentAddress;





}
