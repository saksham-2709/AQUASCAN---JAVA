package com.aquascan.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "metal_concentrations")
public class MetalConcentration {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "metal_name", nullable = false)
    private String metalName;
    
    @Column(name = "concentration", precision = 10, scale = 4)
    private BigDecimal concentration;
    
    @Column(name = "qi_value", precision = 10, scale = 4)
    private BigDecimal qiValue;
    
    @Column(name = "wi_value", precision = 10, scale = 4)
    private BigDecimal wiValue;
    
    @Column(name = "sii_value", precision = 10, scale = 4)
    private BigDecimal siiValue;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_id")
    private Sample sample;
    
    // Constructors
    public MetalConcentration() {}
    
    public MetalConcentration(String metalName, BigDecimal concentration, BigDecimal qiValue, 
                             BigDecimal wiValue, BigDecimal siiValue, Sample sample) {
        this.metalName = metalName;
        this.concentration = concentration;
        this.qiValue = qiValue;
        this.wiValue = wiValue;
        this.siiValue = siiValue;
        this.sample = sample;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getMetalName() { return metalName; }
    public void setMetalName(String metalName) { this.metalName = metalName; }
    
    public BigDecimal getConcentration() { return concentration; }
    public void setConcentration(BigDecimal concentration) { this.concentration = concentration; }
    
    public BigDecimal getQiValue() { return qiValue; }
    public void setQiValue(BigDecimal qiValue) { this.qiValue = qiValue; }
    
    public BigDecimal getWiValue() { return wiValue; }
    public void setWiValue(BigDecimal wiValue) { this.wiValue = wiValue; }
    
    public BigDecimal getSiiValue() { return siiValue; }
    public void setSiiValue(BigDecimal siiValue) { this.siiValue = siiValue; }
    
    public Sample getSample() { return sample; }
    public void setSample(Sample sample) { this.sample = sample; }
}
