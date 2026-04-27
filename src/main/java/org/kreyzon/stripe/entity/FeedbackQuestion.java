package org.kreyzon.stripe.entity;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.enums.QuestionType;

import javax.persistence.*;



@Entity
@Data
public class FeedbackQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String questionText;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_id")
    private FeedbackForm form;

    @Enumerated(EnumType.STRING)
    private QuestionType questionType;

    private int orderIndex;

    @Column(length = 1000)
    private String mcqOptions;

    private boolean required = true;
}
