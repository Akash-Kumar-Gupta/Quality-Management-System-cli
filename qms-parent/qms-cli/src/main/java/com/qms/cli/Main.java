package com.qms.cli;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.ServiceLoader;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.qms.core.config.ConfigLoader;
import com.qms.core.csv.CsvUtil;
import com.qms.core.model.InspectionRecord;
import com.qms.processor.engine.Evaluation;
import com.qms.processor.engine.RuleEngine;
import com.qms.processor.pipeline.PipelineFunctions;
import com.qms.report.ReportWriters;
import com.qms.rules.api.QualityRule;
import com.qms.rules.spi.QualityRuleProvider;

public class Main {
    private static final Logger log = LogManager.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: java -m qms.cli/com.qms.cli.Main <config.properties>");
            System.exit(1);
        }
        Path configPath = Path.of(args[0]);
        Properties config = ConfigLoader.load(configPath);

        // Paths from config
        Path inputCsv = Path.of(config.getProperty("paths.inputCsv", "data/inspections.csv"));
        Path outDetailed = Path.of(config.getProperty("paths.outDetailedCsv", "data/output.csv"));
        Path outAggregated = Path.of(config.getProperty("paths.outAggregatedTxt", "data/aggregated.txt"));
        Path pluginsDir = Path.of(config.getProperty("paths.pluginsDir", "plugins"));

        // Base providers: ServiceLoader from class/module path + plugins ModuleLayer
        List<QualityRuleProvider> providers = new ArrayList<>();

        // Load providers from classpath/modulepath (builtin)
        ServiceLoader.load(QualityRuleProvider.class).forEach(providers::add);

        // Load plugins from directory (ModuleLayer)
        providers.addAll(PluginLoader.loadProviders(pluginsDir));

        // Collect rules from providers
        List<QualityRule> rules = providers.stream()
                .flatMap(p -> p.provide(config).stream())
                .collect(Collectors.toList());

        log.info("Total rules loaded: {}", rules.size());

        // Read records
        List<InspectionRecord> records = CsvUtil.readInspections(inputCsv);

        // Build pipeline functions from config
        int maxDef = ConfigLoader.propInt(config, "pipeline.maxDefectsFilter", 10);
        double minLen = ConfigLoader.propDouble(config, "pipeline.minLengthFilter", Double.NEGATIVE_INFINITY);
        double maxLen = ConfigLoader.propDouble(config, "pipeline.maxLengthFilter", Double.POSITIVE_INFINITY);

        List<Function<List<InspectionRecord>, List<InspectionRecord>>> pipeline = List.of(
                PipelineFunctions.filterByDefectCount(maxDef),
                PipelineFunctions.withinLength(minLen, maxLen)
        );

        // Run pipeline
        List<InspectionRecord> transformed = pipeline.stream()
                .reduce(records, (acc, fn) -> fn.apply(acc), (a, b) -> b); // sequential

        // Evaluate
        RuleEngine engine = new RuleEngine(rules);
        List<Evaluation> evals = engine.evaluateAll(transformed);

        // Aggregate
        Map<String, Long> counts = PipelineFunctions.countsByType(transformed);
        Map<String, Double> avgLen = PipelineFunctions.averageLengthByType(transformed);

        // Write reports
        java.nio.file.Files.createDirectories(outDetailed.getParent());
        java.nio.file.Files.createDirectories(outAggregated.getParent());
        ReportWriters.writeDetailedCsv(outDetailed, evals);
        ReportWriters.writeAggregatedTxt(outAggregated, counts, avgLen);

        log.info("Done. Detailed: {}, Aggregated: {}", outDetailed.toAbsolutePath(), outAggregated.toAbsolutePath());
    }
}
