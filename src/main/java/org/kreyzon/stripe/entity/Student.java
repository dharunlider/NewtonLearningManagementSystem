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
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String nric;
    private String email;
    private String phone;
    private String gender;
    private String dob;
    private String password;
    private String designation;
    private String status;
    private String type;
    private String approve;
    private String profileUrl;
    private boolean certificateStatus;
//    private String studentId;

//    @ElementCollection
//    private List<CourseFee> courseFee = new ArrayList<>();
}