package org.kreyzon.stripe.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Getter
@Setter
public class StudyMaterial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private String fileUrl; // URL of the uploaded file
    private String type;

    @ManyToOne
    @JoinColumn(name = "module_content_id", nullable = false)
    @JsonBackReference
    private ModuleContent moduleContent;
}
