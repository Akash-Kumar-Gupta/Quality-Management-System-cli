module qms.rule.custom 
{
    requires qms.core;
    requires qms.rules;
    requires org.apache.logging.log4j;

    provides com.qms.rules.spi.QualityRuleProvider
        with com.qms.rule.custom.CustomRuleProvider;
}
