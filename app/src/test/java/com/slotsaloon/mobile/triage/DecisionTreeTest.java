package com.slotsaloon.mobile.triage;

import static org.junit.Assert.*;
import org.junit.Test;
import com.slotsaloon.mobile.triage.engine.DecisionTreeEngine;
import com.slotsaloon.mobile.triage.model.ConditionRule;
import com.slotsaloon.mobile.triage.model.QuestionType;
import com.slotsaloon.mobile.triage.model.TriageQuestion;
import com.slotsaloon.mobile.triage.model.TriageSession;
import java.util.Collections;
import java.util.List;

public class DecisionTreeTest {

    @Test
    public void testDynamicQuestionFilteringBasedOnAnswers() {
        DecisionTreeEngine engine = new DecisionTreeEngine();

        TriageQuestion q1 = new TriageQuestion("q1", "Have you colored hair before?", QuestionType.SINGLE_CHOICE, true, 1);
        TriageQuestion q2 = new TriageQuestion("q2", "Did you experience itching or swelling?", QuestionType.SINGLE_CHOICE, true, 2);

        // q2 only shows if q1 == "YES"
        ConditionRule rule = new ConditionRule("q1", "EQUALS", "YES", "SHOW");
        q2.conditionRules = Collections.singletonList(rule);

        engine.addQuestion(q1);
        engine.addQuestion(q2);

        TriageSession session = new TriageSession("s1", "cust1", "svc1");

        // Without answering, only q1 should show
        List<TriageQuestion> active1 = engine.evaluateActiveQuestions(session);
        assertEquals(1, active1.size());
        assertEquals("q1", active1.get(0).id);

        // After answering YES, both should show
        session.answers.put("q1", "YES");
        List<TriageQuestion> active2 = engine.evaluateActiveQuestions(session);
        assertEquals(2, active2.size());
    }
}
