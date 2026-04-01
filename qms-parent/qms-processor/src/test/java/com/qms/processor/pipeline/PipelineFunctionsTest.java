package com.qms.processor.pipeline;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import com.qms.core.model.InspectionRecord;

public class PipelineFunctionsTest {
	void filtersAndAggregates() 
	{
	 var r1 = new InspectionRecord("P1","A",100.0,0,22.0);
	 var r2 = new InspectionRecord("P2","B",98.0,3,25.0);
	 var r3 = new InspectionRecord("P3","A",101.0,1,23.0);
	 List<InspectionRecord> data = List.of(r1, r2, r3);

	 List<InspectionRecord> filtered = PipelineFunctions.filterByDefectCount(1)
	         .andThen(PipelineFunctions.withinLength(99, 101))
	         .apply(data);

	 assertEquals(2, filtered.size(), "Expected r1 and r3 to pass inclusive bounds");
	 var counts = PipelineFunctions.countsByType(filtered);
	 assertEquals(2L, counts.get("A"));
	 var avg = PipelineFunctions.averageLengthByType(filtered);
	 assertEquals((100.0 + 101.0)/2.0, avg.get("A"), 1e-9);
	}
}
