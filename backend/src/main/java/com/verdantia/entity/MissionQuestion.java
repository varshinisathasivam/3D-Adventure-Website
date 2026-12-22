package com.verdantia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "mission_questions")
public class MissionQuestion {
    @Id
    @Column(length = 40)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mission_id", nullable = false)
    private Mission mission;

    @Column(name = "question_order", nullable = false)
    private int questionOrder;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String prompt;

    @Column(name = "options_json", nullable = false, columnDefinition = "TEXT")
    private String optionsJson;

    @Column(name = "correct_index", nullable = false)
    private int correctIndex;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    public MissionQuestion() {}

    public MissionQuestion(String id, Mission mission, int questionOrder, String prompt,
                           String optionsJson, int correctIndex, String explanation) {
        this.id = id;
        this.mission = mission;
        this.questionOrder = questionOrder;
        this.prompt = prompt;
        this.optionsJson = optionsJson;
        this.correctIndex = correctIndex;
        this.explanation = explanation;
    }

    public String getId() { return id; }
    public Mission getMission() { return mission; }
    public int getQuestionOrder() { return questionOrder; }
    public String getPrompt() { return prompt; }
    public String getOptionsJson() { return optionsJson; }
    public int getCorrectIndex() { return correctIndex; }
    public String getExplanation() { return explanation; }
}
