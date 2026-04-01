package com.qms.core.csv;

import com.qms.core.model.InspectionRecord;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CsvUtilTest 
{
    @Test
    void readWriteRoundTrip() throws Exception 
    {
        Path tmp = java.nio.file.Files.createTempFile("qms", ".csv");
        
        CsvUtil.writeLines(tmp, List.of(
                new String[]{"productId","productType","lengthMm","defectCount","temperatureC"},
                new String[]{"P1","A","100.0","0","22.0"},
                new String[]{"P2","B","99.5","1","23.5"}
        ));
        
        List<InspectionRecord> records = CsvUtil.readInspections(tmp);
        assertEquals(2, records.size());
        assertEquals("P1", records.get(0).getProductId());
    }
}
