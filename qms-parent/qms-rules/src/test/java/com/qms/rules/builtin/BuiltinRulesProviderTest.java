package com.qms.rules.builtin;

import com.qms.core.model.InspectionRecord;
import com.qms.rules.api.QualityRule;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class BuiltinRulesProviderTest {
    @Test
    void providesThreeRules() {
        Properties p = new Properties();
        List<QualityRule> rules = new BuiltinRulesProvider().provide(p);
        assertEquals(3, rules.size());
        var r = new InspectionRecord("P1","A",100,0,22);
        assertTrue(rules.stream().allMatch(rule -> rule.evaluate(r).passed()));
    }
}
