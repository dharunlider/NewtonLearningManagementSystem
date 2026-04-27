package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.enums.QuestionTypes;

import javax.persistence.*;

@Entity
@Getter
@Setter
public class AssessmentQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long trentAssessmentId;
    private String questionText;

    @Enumerated(EnumType.STRING)
    private QuestionTypes questionType;

    @Column(length = 2000)
    private String modelAnswer;

    private Integer marks;
    private Integer orderIndex;
}