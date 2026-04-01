module qms.processor 
{
    exports com.qms.processor.engine;
    exports com.qms.processor.pipeline;

    requires qms.core;
    requires qms.rules;
    requires org.apache.logging.log4j;
}
