package com.slotsaloon.mobile.triage.engine;

import com.slotsaloon.mobile.triage.model.ConditionRule;
import java.util.Map;

public class SkipLogicEvaluator {
    public static boolean evaluateRule(ConditionRule rule, Map<String, String> currentAnswers) {
        if (rule == null || rule.dependentQuestionId == null) return true;
        String answer = currentAnswers.get(rule.dependentQuestionId);
        if (answer == null) return false;

        switch (rule.operator) {
            case "EQUALS":
                return answer.equalsIgnoreCase(rule.targetValue);
            case "NOT_EQUALS":
                return !answer.equalsIgnoreCase(rule.targetValue);
            case "CONTAINS":
                return answer.toLowerCase().contains(rule.targetValue.toLowerCase());
            case "GREATER_THAN":
                try {
                    return Double.parseDouble(answer) > Double.parseDouble(rule.targetValue);
                } catch (NumberFormatException e) {
                    return false;
                }
            default:
                return false;
        }
    }
}
