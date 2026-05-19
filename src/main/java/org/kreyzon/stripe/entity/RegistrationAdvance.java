    package org.kreyzon.stripe.entity;

    import lombok.Getter;
    import lombok.Setter;

    import javax.persistence.*;
    import java.time.LocalDate;
    import java.util.ArrayList;
    import java.util.List;

    @Entity
    @Getter
    @Setter
    public class RegistrationAdvance {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private String type;
        private String address;
//        private String brotherName;
//        private String brotherPhoneNo;
        private String citizenship;
//        private String companyname;
//        private String corporatecompanysponsored;
        private String course;
        private Long courseFee;
        private String currentAddress;
        private String designation;
        private Long discountAmount;
        private String dob;
//        private String education;
        private String email;
        private int endModulus;
        private LocalDate enrolledDate;
//        private String employmentstatus;
//        private String fatherName;
//        private String fatherPhoneNo;
        private String name;
        private String gender;
//        private String intake;
        private String nric;
        private String approve;
        private String officephone;
        private String passport;
        private String passportExpiryDate;
        private String password;
        private String phone;
        private String postalcode;
        private String profileUrl;
        private String studentIds;
        private String religion;
//        private String salary;
        private int startModulus;
        private String status;
        private Long registrationFee;

        private String nricdoc;
        private String passportdoc;
        private String educationdoc;
        private LocalDate offerDate;

        @ElementCollection
        private List<InstitutionDetails> institutionDetails;
        @ElementCollection
        private List<WorkExpirence> workExpirences;


        @ElementCollection
        private List<ScheduleDate> scheduleDate;
        @ManyToOne
        @JoinColumn(name = "student_id", nullable = false)
        private Student student;
        @ManyToOne
        @JoinColumn(name = "batch_id", nullable = false)
        private Batch batch;

        @Column(name = "intake_id")
        private String intakeId;


        // Added courseFee as an ElementCollection
        @ElementCollection
        private List<CourseFee> courseFees = new ArrayList<>();


        @Embedded
        private ProjectSchedule projectSchedule;

        @ElementCollection
        private List<EmergencyContact> emergencyContacts;
        private String proofType;
        private LocalDate commencementDate;
        private LocalDate completeDate;
        private LocalDate signDate;

        @ElementCollection
        @CollectionTable(name = "installment_due", joinColumns = @JoinColumn(name = "registration_id"))
        private List<InstallmentDue> installmentDue;

        private String preIntake;
        private boolean certificate;
        private String maritalStatus;

        @ElementCollection
        private List<MarkSheet> markSheets = new ArrayList<>();





    }
