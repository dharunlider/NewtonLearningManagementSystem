package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.entity.*;

import java.time.LocalDate;

import java.util.List;


@Getter
@Setter
public class EnrollmentDTO {
    private Long id;  // matches RegistrationAdvance id
    private String type;  // matches RegistrationAdvance type
    private String address;  // matches RegistrationAdvance address
    private String brotherName;  // matches RegistrationAdvance brotherName
    private String brotherPhoneNo;  // matches RegistrationAdvance brotherPhoneNo
    private String citizenship;  // matches RegistrationAdvance citizenship
    private String companyname;  // matches RegistrationAdvance companyname
    private String course;  // matches RegistrationAdvance course
    private Long courseFee;  // matches RegistrationAdvance courseFee
    private String currentAddress;  // matches RegistrationAdvance currentAddress
    private String designation;  // matches RegistrationAdvance designation
    private Long discountAmount;  // matches RegistrationAdvance discountAmount
    private String dob;  // matches RegistrationAdvance dob
    private String education;  // matches RegistrationAdvance education
    private String email;  // matches RegistrationAdvance email
    private LocalDate enrollmentDate;  // Enrollment date for the RegistrationAdvance
    private LocalDate offerDate;
    private String employmentstatus;  // matches RegistrationAdvance employmentstatus
    private String fatherName;  // matches RegistrationAdvance fatherName
    private String fatherPhoneNo;  // matches RegistrationAdvance fatherPhoneNo
    private String name;  // matches RegistrationAdvance name
    private String gender;  // matches RegistrationAdvance gender
    private String intake;  // matches RegistrationAdvance intake
    private String nric;  // matches RegistrationAdvance nric
    private String officephone;  // matches RegistrationAdvance officephone
    private String passport;  // matches RegistrationAdvance passport
    private String passportExpiryDate;  // matches RegistrationAdvance passportExpiryDate
    private String password;  // matches RegistrationAdvance password
    private String phone;  // matches RegistrationAdvance phone
    private String postalcode;  // matches RegistrationAdvance postalcode
    private String profileUrl;  // matches RegistrationAdvance profileUrl
    private String race;  // matches RegistrationAdvance race
    private String religion;  // matches RegistrationAdvance religion
    private int startModulus;  // matches RegistrationAdvance startModulus
    private String status;  // matches RegistrationAdvance status
    private Long batchId;  // maps to RegistrationAdvance batch
    private String intakeId;  // maps to RegistrationAdvance intakeId

    // Fields not present in RegistrationAdvance
    private String salary;  // not present in RegistrationAdvance
    private String corporatecompanysponsored;  // not present in RegistrationAdvance
    private Long registrationFee;  // not present in RegistrationAdvance
    private int endModulus;  // not present in RegistrationAdvance
    private String approve;  // not present in RegistrationAdvance

    private String nricdoc;
    private String passportdoc;
    private String educationdoc;

    private LocalDate commencementDate;
    private LocalDate completeDate;
    private String studentIds;

    private List<InstitutionDetails> institutionDetails;  // matches RegistrationAdvance institutionDetails
    private List<WorkExpirence> workExpirences;
    private List<ScheduleDate> scheduleDate;
    private ProjectSchedule projectSchedule;
    private List<EmergencyContact> emergencyContacts;

    private LocalDate signDate;
    private String preIntake;
    private String maritalStatus;



}