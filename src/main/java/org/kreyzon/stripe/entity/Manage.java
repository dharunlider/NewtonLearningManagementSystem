package org.kreyzon.stripe.entity;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
public class Manage {
    @Id
    @GeneratedValue
    private Long id;
    @Column(name = "batch_id")
    private Long batch_id;
    private String sName;
    private String sEmail;
    private String sPhone;
    private String course;
    private String nric;

    private boolean status;
    private LocalDate registered;


    private boolean certificate;

    public String getNric() {
        return nric;
    }

    public void setNric(String nric) {
        this.nric = nric;
    }

    public boolean isCertificate() {
        return certificate;
    }

    public void setCertificate(boolean certificate) {
        this.certificate = certificate;
    }

    public String getsId() {
        return sId;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public void setsId(String sId) {
        this.sId = sId;
    }

    private String sId;

    public Manage() {
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBatch_id() {
        return this.batch_id;
    }

    public void setBatch_id(Long batch_id) {
        this.batch_id = batch_id;
    }

    public String getsName() {
        return this.sName;
    }

    public void setsName(String sName) {
        this.sName = sName;
    }

    public String getsEmail() {
        return this.sEmail;
    }

    public void setsEmail(String sEmail) {
        this.sEmail = sEmail;
    }

    public String getsPhone() {
        return this.sPhone;
    }

    public void setsPhone(String sPhone) {
        this.sPhone = sPhone;
    }

    public boolean isStatus() {
        return this.status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public LocalDate getRegistered() {
        return this.registered;
    }

    public void setRegistered(LocalDate registered) {
        this.registered = registered;
    }


}
