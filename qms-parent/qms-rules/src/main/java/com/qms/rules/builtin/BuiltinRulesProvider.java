package com.qms.rules.builtin;

import com.qms.core.model.InspectionRecord;

import java.util.List;


import com.qms.core.config.ConfigLoader;
import com.qms.rules.api.QualityRule;
import com.qms.rules.api.RuleResult;
import com.qms.rules.spi.QualityRuleProvider;

import java.util.Properties;

public class BuiltinRulesProvider implements QualityRuleProvider {

    @Override
    public List<QualityRule> provide(Properties config) {
        int maxDefects = ConfigLoader.propInt(config, "rules.maxDefects", 2);
        double minLen = ConfigLoader.propDouble(config, "rules.minLengthMm", 99.0);
        double maxLen = ConfigLoader.propDouble(config, "rules.maxLengthMm", 101.0);
        double minTemp = ConfigLoader.propDouble(config, "rules.minTempC", 18.0);
        double maxTemp = ConfigLoader.propDouble(config, "rules.maxTempC", 28.0);

        QualityRule defectRule = (InspectionRecord r) -> {
            boolean ok = r.getDefectCount() <= maxDefects;
            return ok ? RuleResult.pass("DefectCountRule",
                    "defects=" + r.getDefectCount() + " ≤ " + maxDefects)
                      : RuleResult.fail("DefectCountRule",
                    "defects=" + r.getDefectCount() + " > " + maxDefects);
        };

        QualityRule lengthRule = (InspectionRecord r) -> {
            boolean ok = r.getLengthMm() >= minLen && r.getLengthMm() <= maxLen;
            return ok ? RuleResult.pass("LengthRangeRule",
                    r.getLengthMm() + " in [" + minLen + "," + maxLen + "]")
                      : RuleResult.fail("LengthRangeRule",
                    r.getLengthMm() + " out of [" + minLen + "," + maxLen + "]");
        };

        QualityRule tempRule = (InspectionRecord r) -> {
            boolean ok = r.getTemperatureC() >= minTemp && r.getTemperatureC() <= maxTemp;
            return ok ? RuleResult.pass("TemperatureRangeRule",
                    r.getTemperatureC() + " in [" + minTemp + "," + maxTemp + "]")
                      : RuleResult.fail("TemperatureRangeRule",
                    r.getTemperatureC() + " out of [" + minTemp + "," + maxTemp + "]");
        };

        return List.of(defectRule, lengthRule, tempRule);
    }

    @Override
    public String providerName() {
        return "builtin";
    }
}
