package com.qms.rules.api;

import com.qms.core.model.InspectionRecord;


@FunctionalInterface
public interface QualityRule 
{
    RuleResult evaluate(InspectionRecord record);
    default String name() 
    { 
    	return getClass().getSimpleName();
    }
}
