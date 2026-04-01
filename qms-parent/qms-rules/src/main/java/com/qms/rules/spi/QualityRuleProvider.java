package com.qms.rules.spi;

import com.qms.rules.api.QualityRule;

import java.util.List;
import java.util.Properties;

public interface QualityRuleProvider 
{
    List<QualityRule> provide(Properties config);
    String providerName();
}
