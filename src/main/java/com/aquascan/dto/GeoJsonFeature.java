package com.aquascan.dto;

import java.math.BigDecimal;
import java.util.Map;

public class GeoJsonFeature {
    private String sampleId;
    private Integer noOfMetals;
    private Map<String, BigDecimal> allMetalConc;
    private Geometry geometry;
    private Boolean latitudeAndLongitudePresent;
    private BigDecimal hmpi;
    private String category;
    
    public GeoJsonFeature() {}
    
    // Getters and Setters
    public String getSampleId() { return sampleId; }
    public void setSampleId(String sampleId) { this.sampleId = sampleId; }
    
    public Integer getNoOfMetals() { return noOfMetals; }
    public void setNoOfMetals(Integer noOfMetals) { this.noOfMetals = noOfMetals; }
    
    public Map<String, BigDecimal> getAllMetalConc() { return allMetalConc; }
    public void setAllMetalConc(Map<String, BigDecimal> allMetalConc) { this.allMetalConc = allMetalConc; }
    
    public Geometry getGeometry() { return geometry; }
    public void setGeometry(Geometry geometry) { this.geometry = geometry; }
    
    public Boolean getLatitudeAndLongitudePresent() { return latitudeAndLongitudePresent; }
    public void setLatitudeAndLongitudePresent(Boolean latitudeAndLongitudePresent) { 
        this.latitudeAndLongitudePresent = latitudeAndLongitudePresent; 
    }
    
    public BigDecimal getHmpi() { return hmpi; }
    public void setHmpi(BigDecimal hmpi) { this.hmpi = hmpi; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public static class Geometry {
        private String type;
        private double[] coordinates;
        
        public Geometry() {}
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public double[] getCoordinates() { return coordinates; }
        public void setCoordinates(double[] coordinates) { this.coordinates = coordinates; }
    }
}
