module qms.rules
{
    exports com.qms.rules.api;
    exports com.qms.rules.spi;

    requires qms.core;              
    requires org.apache.logging.log4j;

    provides com.qms.rules.spi.QualityRuleProvider
        with com.qms.rules.builtin.BuiltinRulesProvider;
}
