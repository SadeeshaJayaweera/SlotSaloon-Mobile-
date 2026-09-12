package com.slotsaloon.mobile.triage.model;

import java.io.Serializable;
import java.util.List;

public class TriageQuestion implements Serializable {
    public String id;
    public String serviceCategoryId;
    public String title;
    public String subtitle;
    public QuestionType type;
    public boolean isRequired;
    public List<TriageOption> options;
    public List<ConditionRule> conditionRules;
    public int displayOrder;

    public TriageQuestion() {}

    public TriageQuestion(String id, String title, QuestionType type, boolean isRequired, int displayOrder) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.isRequired = isRequired;
        this.displayOrder = displayOrder;
    }
}
