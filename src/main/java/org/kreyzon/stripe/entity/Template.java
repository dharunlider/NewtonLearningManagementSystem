package org.kreyzon.stripe.entity;

import javax.persistence.*;
import java.util.Map;

@Entity
public class Template {
    public Map<String, String> getPdfLabels() {
        return pdfLabels;
    }

    public void setPdfLabels(Map<String, String> pdfLabels) {
        this.pdfLabels = pdfLabels;
    }

    @Id
    @GeneratedValue
    private Long id;
    private String type;
    private String batchId; // Renamed from courseId
    private String learningOutcome;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getBatchId() { // Renamed from getCourseId
        return batchId;
    }

    public void setBatchId(String batchId) { // Renamed from setCourseId
        this.batchId = batchId;
    }

    public String getLearningOutcome() {
        return learningOutcome;
    }

    public void setLearningOutcome(String learningOutcome) {
        this.learningOutcome = learningOutcome;
    }

    public Map<String, String> getQuestLabels() {
        return questLabels;
    }

    public void setQuestLabels(Map<String, String> questLabels) {
        this.questLabels = questLabels;
    }

    public Map<String, String> getCriteria() {
        return criteria;
    }

    public void setCriteria(Map<String, String> criteria) {
        this.criteria = criteria;
    }

    @ElementCollection
    @CollectionTable(name = "quest_labels", joinColumns = @JoinColumn(name = "template_id"))
    @MapKeyColumn(name = "label_key")
    @Column(name = "label_value")
    private Map<String, String> questLabels;

    @ElementCollection
    @CollectionTable(name = "pdf_labels", joinColumns = @JoinColumn(name = "template_id"))
    @MapKeyColumn(name = "pdf_key")
    @Column(name = "pdf_value")
    private Map<String, String> pdfLabels;

    @ElementCollection
    @CollectionTable(name = "criteria", joinColumns = @JoinColumn(name = "template_id"))
    @MapKeyColumn(name = "criteria_key")
    @Column(name = "criteria_value")
    private Map<String, String> criteria;
}
