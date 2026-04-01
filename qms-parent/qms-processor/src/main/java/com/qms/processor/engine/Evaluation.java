
// qms-processor/src/main/java/com/qms/processor/engine/Evaluation.java
package com.qms.processor.engine;

import com.qms.core.model.InspectionRecord;
import com.qms.rules.api.RuleResult;

import java.util.List;

public record Evaluation(InspectionRecord record, List<RuleResult> results) 
{
    public boolean allPassed() 
    { 
        return results.stream().allMatch(RuleResult::passed); 
    }
}
