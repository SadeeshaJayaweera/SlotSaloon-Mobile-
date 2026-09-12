package com.slotsaloon.mobile.triage.engine;

import com.slotsaloon.mobile.triage.model.ConditionRule;
import com.slotsaloon.mobile.triage.model.TriageQuestion;
import com.slotsaloon.mobile.triage.model.TriageSession;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DecisionTreeEngine {
    private final List<TriageQuestion> mQuestionPool = new ArrayList<>();

    public void addQuestion(TriageQuestion question) {
        mQuestionPool.add(question);
        Collections.sort(mQuestionPool, Comparator.comparingInt(q -> q.displayOrder));
    }

    public List<TriageQuestion> evaluateActiveQuestions(TriageSession session) {
        List<TriageQuestion> activeList = new ArrayList<>();

        for (TriageQuestion q : mQuestionPool) {
            boolean shouldShow = true;
            if (q.conditionRules != null && !q.conditionRules.isEmpty()) {
                for (ConditionRule rule : q.conditionRules) {
                    if ("SHOW".equalsIgnoreCase(rule.action)) {
                        shouldShow = SkipLogicEvaluator.evaluateRule(rule, session.answers);
                    } else if ("HIDE".equalsIgnoreCase(rule.action)) {
                        if (SkipLogicEvaluator.evaluateRule(rule, session.answers)) {
                            shouldShow = false;
                            break;
                        }
                    }
                }
            }
            if (shouldShow) {
                activeList.add(q);
            }
        }
        return activeList;
    }
}
