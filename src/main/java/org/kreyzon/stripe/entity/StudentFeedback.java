package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
public class StudentFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private RegistrationAdvance registrationAdvance;

    private String studentName;

    private String intakeId;

    private Long batchId;

    private LocalDateTime submittedAt = LocalDateTime.now();

    private Long studentId;


    @OneToMany(mappedBy = "studentFeedback", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<FeedbackAnswer> answers;
}
