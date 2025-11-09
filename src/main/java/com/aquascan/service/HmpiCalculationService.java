package com.aquascan.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Service
public class HmpiCalculationService {
    
    // Standard limits for heavy metals (mg/L)
    private static final Map<String, BigDecimal> STANDARD_LIMITS = new HashMap<>();
    
    static {
        STANDARD_LIMITS.put("Mercury", new BigDecimal("0.001"));
        STANDARD_LIMITS.put("Lead", new BigDecimal("0.01"));
        STANDARD_LIMITS.put("Cadmium", new BigDecimal("0.003"));
        STANDARD_LIMITS.put("Arsenic", new BigDecimal("0.01"));
        STANDARD_LIMITS.put("Chromium", new BigDecimal("0.05"));
        STANDARD_LIMITS.put("Nickel", new BigDecimal("0.02"));
        STANDARD_LIMITS.put("Copper", new BigDecimal("2.0"));
        STANDARD_LIMITS.put("Zinc", new BigDecimal("3.0"));
        STANDARD_LIMITS.put("Iron", new BigDecimal("0.3"));
        STANDARD_LIMITS.put("Manganese", new BigDecimal("0.1"));
    }
    
    // Metal keywords for column detection
    private static final Map<String, String[]> METAL_KEYWORDS = new HashMap<>();
    
    static {
        METAL_KEYWORDS.put("Mercury", new String[]{"hg", "mercury", "hg_conc", "mercury_conc", "merc"});
        METAL_KEYWORDS.put("Lead", new String[]{"pb", "lead", "pb_conc", "lead_conc"});
        METAL_KEYWORDS.put("Cadmium", new String[]{"cd", "cadmium", "cd_conc"});
        METAL_KEYWORDS.put("Arsenic", new String[]{"as", "arsenic", "as_conc"});
        METAL_KEYWORDS.put("Chromium", new String[]{"cr", "chromium", "cr_conc"});
        METAL_KEYWORDS.put("Nickel", new String[]{"ni", "nickel", "ni_conc"});
        METAL_KEYWORDS.put("Copper", new String[]{"cu", "copper", "cu_conc"});
        METAL_KEYWORDS.put("Zinc", new String[]{"zn", "zinc", "zn_conc"});
        METAL_KEYWORDS.put("Iron", new String[]{"fe", "iron", "fe_conc"});
        METAL_KEYWORDS.put("Manganese", new String[]{"mn", "manganese", "mn_conc"});
    }
    
    public Map<String, BigDecimal> getStandardLimits() {
        return new HashMap<>(STANDARD_LIMITS);
    }
    
    public Map<String, String[]> getMetalKeywords() {
        return new HashMap<>(METAL_KEYWORDS);
    }
    
    /**
     * Calculate HMPI for a single sample
     */
    public HmpiResult calculateHmpi(Map<String, BigDecimal> metalConcentrations) {
        Map<String, BigDecimal> validMetals = new HashMap<>();
        
        // Filter only metals that have standard limits
        for (Map.Entry<String, BigDecimal> entry : metalConcentrations.entrySet()) {
            String metal = entry.getKey();
            BigDecimal concentration = entry.getValue();
            
            if (STANDARD_LIMITS.containsKey(metal) && concentration != null && 
                concentration.compareTo(BigDecimal.ZERO) > 0) {
                validMetals.put(metal, concentration);
            }
        }
        
        if (validMetals.isEmpty()) {
            return new HmpiResult(BigDecimal.ZERO, "No valid metals found", new HashMap<>());
        }
        
        // Calculate Wi_total
        BigDecimal wiTotal = BigDecimal.ZERO;
        for (String metal : validMetals.keySet()) {
            BigDecimal si = STANDARD_LIMITS.get(metal);
            wiTotal = wiTotal.add(BigDecimal.ONE.divide(si, 10, RoundingMode.HALF_UP));
        }
        
        // Calculate individual indices
        Map<String, MetalIndex> metalIndices = new HashMap<>();
        BigDecimal hmpi = BigDecimal.ZERO;
        
        for (Map.Entry<String, BigDecimal> entry : validMetals.entrySet()) {
            String metal = entry.getKey();
            BigDecimal ci = entry.getValue();
            BigDecimal si = STANDARD_LIMITS.get(metal);
            
            // Convert μg/L → mg/L if concentration is much higher than standard
            if (ci.compareTo(si.multiply(new BigDecimal("100"))) > 0) {
                ci = ci.divide(new BigDecimal("1000"), 10, RoundingMode.HALF_UP);
            }
            
            // Calculate Qi = (Ci / Si) * 100
            BigDecimal qi = ci.divide(si, 10, RoundingMode.HALF_UP)
                              .multiply(new BigDecimal("100"));
            
            // Calculate Wi = (1 / Si) / Wi_total
            BigDecimal wi = BigDecimal.ONE.divide(si, 10, RoundingMode.HALF_UP)
                                         .divide(wiTotal, 10, RoundingMode.HALF_UP);
            
            // Calculate SIi = Qi * Wi
            BigDecimal sii = qi.multiply(wi);
            
            metalIndices.put(metal, new MetalIndex(ci, qi, wi, sii));
            hmpi = hmpi.add(sii);
        }
        
        // Determine category
        String category = determineCategory(hmpi);
        
        return new HmpiResult(hmpi.setScale(4, RoundingMode.HALF_UP), category, metalIndices);
    }
    
    private String determineCategory(BigDecimal hmpi) {
        if (hmpi.compareTo(new BigDecimal("60")) <= 0) {
            return "Safe";
        } else if (hmpi.compareTo(new BigDecimal("100")) <= 0) {
            return "Moderate";
        } else {
            return "High";
        }
    }
    
    // Inner classes for result structure
    public static class HmpiResult {
        private final BigDecimal hmpi;
        private final String category;
        private final Map<String, MetalIndex> metalIndices;
        
        public HmpiResult(BigDecimal hmpi, String category, Map<String, MetalIndex> metalIndices) {
            this.hmpi = hmpi;
            this.category = category;
            this.metalIndices = metalIndices;
        }
        
        public BigDecimal getHmpi() { return hmpi; }
        public String getCategory() { return category; }
        public Map<String, MetalIndex> getMetalIndices() { return metalIndices; }
    }
    
    public static class MetalIndex {
        private final BigDecimal concentration;
        private final BigDecimal qi;
        private final BigDecimal wi;
        private final BigDecimal sii;
        
        public MetalIndex(BigDecimal concentration, BigDecimal qi, BigDecimal wi, BigDecimal sii) {
            this.concentration = concentration;
            this.qi = qi;
            this.wi = wi;
            this.sii = sii;
        }
        
        public BigDecimal getConcentration() { return concentration; }
        public BigDecimal getQi() { return qi; }
        public BigDecimal getWi() { return wi; }
        public BigDecimal getSii() { return sii; }
    }
}
