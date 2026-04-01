package com.qms.processor.pipeline;

import com.qms.core.model.InspectionRecord;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class PipelineFunctions {
    private PipelineFunctions() {}

    public static Function<List<InspectionRecord>, List<InspectionRecord>> filterByDefectCount(int maxDefects) {
        return list -> list.stream()
                .filter(r -> r.getDefectCount() <= maxDefects)
                .collect(Collectors.toList());
    }

    public static Function<List<InspectionRecord>, List<InspectionRecord>> withinLength(double min, double max) {
        return list -> list.stream().filter(r -> r.getLengthMm() >= min && r.getLengthMm() <= max)
                .collect(Collectors.toList());
    }

    public static Map<String, Double> averageLengthByType(List<InspectionRecord> list) {
        return list.stream().collect(Collectors.groupingBy(
                InspectionRecord::getProductType,
                Collectors.averagingDouble(InspectionRecord::getLengthMm)
        ));
    }

    public static Map<String, Long> countsByType(List<InspectionRecord> list) {
        return list.stream().collect(Collectors.groupingBy(
                InspectionRecord::getProductType,
                Collectors.counting()
        ));
    }
}
