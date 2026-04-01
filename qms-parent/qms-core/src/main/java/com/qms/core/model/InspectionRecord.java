package com.qms.core.model;

import java.util.Objects;

public class InspectionRecord
{
    private final String productId;
    private final String productType;
    private final double lengthMm;
    private final int defectCount;
    private final double temperatureC;

    public InspectionRecord(String productId, String productType, double lengthMm, int defectCount, double temperatureC) 
    {
        this.productId = productId;
        this.productType = productType;
        this.lengthMm = lengthMm;
        this.defectCount = defectCount;
        this.temperatureC = temperatureC;
    }
    
    public String getProductId() 
    { 
    	return productId; 
    }
    
    public String getProductType() 
    { 
    	return productType;
    }
    
    public double getLengthMm()
    { 
    	return lengthMm;
    }
    
    public int getDefectCount() 
    {
    	return defectCount; 
    }
    
    public double getTemperatureC()
    {
    	return temperatureC;
    }

    @Override public String toString() 
    {
        return "InspectionRecord{" + productId + ", " + productType + ", " +
               lengthMm + "mm, defects=" + defectCount + ", temp=" + temperatureC + "}";
    }
    
    @Override public boolean equals(Object o) 
    {
        if (this == o) return true;
        if (!(o instanceof InspectionRecord that)) return false;
        return Double.compare(that.lengthMm, lengthMm) == 0
                && defectCount == that.defectCount
                && Double.compare(that.temperatureC, temperatureC) == 0
                && Objects.equals(productId, that.productId)
                && Objects.equals(productType, that.productType);
    }
    
    @Override public int hashCode() 
    {
        return Objects.hash(productId, productType, lengthMm, defectCount, temperatureC);
    }
}
