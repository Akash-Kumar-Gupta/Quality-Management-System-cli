package com.qms.report;

import com.qms.core.csv.CsvUtil;
import com.qms.processor.engine.Evaluation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public final class ReportWriters {
    private static final Logger log = LogManager.getLogger(ReportWriters.class);
    private ReportWriters(){}

    public static void writeDetailedCsv(Path out, List<Evaluation> evals) throws IOException {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"productId","productType","lengthMm","defectCount","temperatureC","allPassed","messages"});
        for (Evaluation e : evals) {
            String messages = e.results().stream().map(r -> r.ruleName() + ":" + (r.passed() ? "PASS" : "FAIL") + "(" + r.message() + ")").collect(Collectors.joining("|"));
            rows.add(new String[]{
                    e.record().getProductId(),
                    e.record().getProductType(),
                    String.valueOf(e.record().getLengthMm()),
                    String.valueOf(e.record().getDefectCount()),
                    String.valueOf(e.record().getTemperatureC()),
                    String.valueOf(e.allPassed()),
                    messages
            });
        }
        CsvUtil.writeLines(out, rows);
    }

    public static void writeAggregatedTxt(Path out, Map<String, Long> countsByType,
                                          Map<String, Double> avgLengthByType) throws IOException {
        log.info("Writing aggregated TXT to {}", out);
        List<String> lines = new ArrayList<>();
        lines.add("=== Aggregated Report ===");
        lines.add("Counts by product type:");
        countsByType.forEach((k,v) -> lines.add(" - " + k + ": " + v));
        lines.add("");
        lines.add("Average length (mm) by product type:");
        avgLengthByType.forEach((k,v) -> lines.add(" - " + k + ": " + String.format("%.3f", v)));

        java.nio.file.Files.write(out, lines);
    }
}

