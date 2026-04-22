package org.kreyzon.stripe.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Curriculum {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private String name ;

    private Long batchid ;
    private LocalDateTime createdAt;

    public Long getBatchid() {
        return batchid;
    }

    public void setBatchid(Long batchid) {
        this.batchid = batchid;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

//    public Long getCourseid() {
//        return courseid;
//    }
//
//    public void setCourseid(Long courseid) {
//        this.courseid = courseid;
//    }


}
