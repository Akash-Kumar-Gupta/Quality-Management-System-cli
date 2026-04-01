package com.qms.processor.engine;

import com.qms.core.model.InspectionRecord;
import com.qms.rules.api.QualityRule;

import java.util.List;
import java.util.stream.Collectors;

public class RuleEngine {
    private final List<QualityRule> rules;
    public RuleEngine(List<QualityRule> rules) { this.rules = List.copyOf(rules); }

    public Evaluation evaluate(InspectionRecord record) {
        List<com.qms.rules.api.RuleResult> results = rules.stream()
                .map(rule -> rule.evaluate(record))
                .collect(Collectors.toList());
        return new Evaluation(record, results);
    }

    public List<Evaluation> evaluateAll(List<InspectionRecord> records) {
        return records.stream().map(this::evaluate).collect(Collectors.toList());
    }
}
