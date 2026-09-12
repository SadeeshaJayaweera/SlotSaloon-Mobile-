package com.slotsaloon.mobile.triage.model;

import java.io.Serializable;

public class ConditionRule implements Serializable {
    public String dependentQuestionId;
    public String operator; // EQUALS, NOT_EQUALS, CONTAINS, GREATER_THAN
    public String targetValue;
    public String action; // SHOW, HIDE, REQUIRE_PATCH_TEST, DISQUALIFY

    public ConditionRule() {}

    public ConditionRule(String dependentQuestionId, String operator, String targetValue, String action) {
        this.dependentQuestionId = dependentQuestionId;
        this.operator = operator;
        this.targetValue = targetValue;
        this.action = action;
    }
}
