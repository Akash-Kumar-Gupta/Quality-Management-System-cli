package com.qms.core.csv;

import com.qms.core.model.InspectionRecord;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CsvUtil {
    private static final Logger log = LogManager.getLogger(CsvUtil.class);

    private CsvUtil() {}

    public static List<InspectionRecord> readInspections(Path csvPath) throws IOException {
        log.info("Reading inspections from {}", csvPath);
        List<InspectionRecord> list = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(csvPath)) {
            String line;
            boolean headerSkipped = false;
            while ((line = br.readLine()) != null) {
                if (!headerSkipped) { headerSkipped = true; continue; } // skip header
                String[] parts = line.split(",", -1);
                if (parts.length < 5) {
                    log.warn("Skipping malformed line: {}", line);
                    continue;
                }
                list.add(new InspectionRecord(
                        parts[0].trim(),
                        parts[1].trim(),
                        Double.parseDouble(parts[2].trim()),
                        Integer.parseInt(parts[3].trim()),
                        Double.parseDouble(parts[4].trim())
                ));
            }
        }
        log.info("Loaded {} records", list.size());
        return list;
    }

    public static void writeLines(Path csvPath, List<String[]> rows) throws IOException {
        log.info("Writing CSV to {}", csvPath);
        try (BufferedWriter bw = Files.newBufferedWriter(csvPath)) {
            for (String[] row : rows) {
                bw.write(String.join(",", row));
                bw.newLine();
            }
        }
        log.info("CSV written to {}", csvPath);
    }
}
