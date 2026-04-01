module qms.cli
{
    requires qms.core;
    requires qms.rules;
    requires qms.processor;
    requires qms.report;

    requires org.apache.logging.log4j;
    requires org.apache.logging.log4j.core;

    uses com.qms.rules.spi.QualityRuleProvider;
}
