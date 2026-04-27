package org.kreyzon.stripe.entity;


import lombok.Data;
import org.kreyzon.stripe.enums.FeedbackType;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class FeedbackForm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Enumerated(EnumType.STRING)
    private FeedbackType feedbackType;

    private Long batchId;
    private String intakeId;

    private Integer moduleNumber;
    private String moduleName;

    private boolean active = true;

    @OneToMany(mappedBy = "form", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    private List<FeedbackQuestion> questions = new ArrayList<>();
}