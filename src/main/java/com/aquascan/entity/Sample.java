package com.aquascan.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "samples")
public class Sample {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "sample_id")
    private String sampleId;
    
    @Column(name = "latitude")
    private Double latitude;
    
    @Column(name = "longitude")
    private Double longitude;
    
    @Column(name = "hmpi_value", precision = 10, scale = 4)
    private BigDecimal hmpiValue;
    
    @Column(name = "category")
    private String category;
    
    @Column(name = "no_of_metals")
    private Integer noOfMetals;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_session_id")
    private AnalysisSession analysisSession;
    
    @OneToMany(mappedBy = "sample", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<MetalConcentration> metalConcentrations;
    
    // Constructors
    public Sample() {}
    
    public Sample(String sampleId, Double latitude, Double longitude, BigDecimal hmpiValue, 
                  String category, Integer noOfMetals, AnalysisSession analysisSession) {
        this.sampleId = sampleId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.hmpiValue = hmpiValue;
        this.category = category;
        this.noOfMetals = noOfMetals;
        this.analysisSession = analysisSession;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getSampleId() { return sampleId; }
    public void setSampleId(String sampleId) { this.sampleId = sampleId; }
    
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    
    public BigDecimal getHmpiValue() { return hmpiValue; }
    public void setHmpiValue(BigDecimal hmpiValue) { this.hmpiValue = hmpiValue; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public Integer getNoOfMetals() { return noOfMetals; }
    public void setNoOfMetals(Integer noOfMetals) { this.noOfMetals = noOfMetals; }
    
    public AnalysisSession getAnalysisSession() { return analysisSession; }
    public void setAnalysisSession(AnalysisSession analysisSession) { this.analysisSession = analysisSession; }
    
    public java.util.List<MetalConcentration> getMetalConcentrations() { return metalConcentrations; }
    public void setMetalConcentrations(java.util.List<MetalConcentration> metalConcentrations) { 
        this.metalConcentrations = metalConcentrations; 
    }
}
