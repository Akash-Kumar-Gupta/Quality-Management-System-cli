
package com.qms.rule.custom;

import com.qms.core.config.ConfigLoader;
import com.qms.core.model.InspectionRecord;
import com.qms.rules.api.QualityRule;
import com.qms.rules.api.RuleResult;
import com.qms.rules.spi.QualityRuleProvider;

import java.util.List;
import java.util.Properties;

public class CustomRuleProvider implements QualityRuleProvider {

    @Override
    public List<QualityRule> provide(Properties config) {
        double maxTempDelta = ConfigLoader.propDouble(config, "custom.maxTempDeltaC", 0.5);

        QualityRule stabilityRule = (InspectionRecord r) -> {
            double baseline = switch (r.getProductType()) {
                case "A" -> 22.0;
                case "B" -> 24.0;
                default -> 23.0;
            };
            double delta = Math.abs(r.getTemperatureC() - baseline);
            boolean ok = delta <= maxTempDelta;

            return ok
                ? RuleResult.pass("TempStabilityRule", "Δ=" + String.format("%.2f", delta))
                : RuleResult.fail("TempStabilityRule", "Δ=" + String.format("%.2f", delta) + " > " + maxTempDelta);
        };

        return List.of(stabilityRule);
    }

    @Override
    public String providerName() {
        return "custom-temp-stability";
    }
}
