package org.kreyzon.stripe.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.List;

@Entity
@Getter
@Setter
public class ModuleContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // Name of the module content

    private Long batchId; // Store batchId as a long directly


    @OneToMany(mappedBy = "moduleContent", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<StudyMaterial> files;
}
