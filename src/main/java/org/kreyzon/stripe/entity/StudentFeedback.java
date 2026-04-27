package org.kreyzon.stripe.entity;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(
        uniqueConstraints = @UniqueConstraint(columnNames = {"studentId", "form_id"})
)
public class StudentFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;
    private String studentName;

    private Long batchId;
    private String intakeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_id")
    private FeedbackForm feedbackForm;

    private LocalDateTime submittedAt = LocalDateTime.now();

    @OneToMany(mappedBy = "studentFeedback", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FeedbackAnswer> answers = new ArrayList<>();
}