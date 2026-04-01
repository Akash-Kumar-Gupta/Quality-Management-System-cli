package com.qms.rules.api;

public record RuleResult(String ruleName, boolean passed, String message) 
{
    public static RuleResult pass(String name, String msg) 
    { 
    	return new RuleResult(name, true, msg); 
    }
    
    public static RuleResult fail(String name, String msg) 
    { 
    	return new RuleResult(name, false, msg);
    }
}
