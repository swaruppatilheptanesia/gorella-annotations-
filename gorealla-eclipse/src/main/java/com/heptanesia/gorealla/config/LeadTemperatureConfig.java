package com.heptanesia.gorealla.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Configuration properties for Lead Temperature Thresholds
 * 
 * Reads configuration from application.properties:
 * - lead.temperature.cold.max
 * - lead.temperature.warm.max
 * - lead.temperature.hot.min
 * 
 * Temperature Categories:
 * - Cold: 0 to cold.max (default: 0-30)
 * - Warm: cold.max+1 to warm.max (default: 31-60)
 * - Hot: hot.min to 100 (default: 61-100)
 * 
 * Usage: Inject this config class to determine temperature category from score
 */
@Configuration
@ConfigurationProperties(prefix = "lead.temperature")
public class LeadTemperatureConfig {
    
    private Cold cold = new Cold();
    private Warm warm = new Warm();
    private Hot hot = new Hot();
    
    /**
     * Cold lead thresholds
     */
    public static class Cold {
        private Integer max = 30;
        
        public Integer getMax() {
            return max;
        }
        
        public void setMax(Integer max) {
            this.max = max;
        }
    }
    
    /**
     * Warm lead thresholds
     */
    public static class Warm {
        private Integer max = 60;
        
        public Integer getMax() {
            return max;
        }
        
        public void setMax(Integer max) {
            this.max = max;
        }
    }
    
    /**
     * Hot lead thresholds
     */
    public static class Hot {
        private Integer min = 61;
        
        public Integer getMin() {
            return min;
        }
        
        public void setMin(Integer min) {
            this.min = min;
        }
    }
    
    // Main getters and setters
    public Cold getCold() {
        return cold;
    }
    
    public void setCold(Cold cold) {
        this.cold = cold;
    }
    
    public Warm getWarm() {
        return warm;
    }
    
    public void setWarm(Warm warm) {
        this.warm = warm;
    }
    
    public Hot getHot() {
        return hot;
    }
    
    public void setHot(Hot hot) {
        this.hot = hot;
    }
    
    /**
     * Utility method to determine temperature category from score
     * 
     * @param score Temperature score (0-100)
     * @return Temperature category: "Cold", "Warm", or "Hot"
     */
    public String getTemperatureCategory(BigDecimal score) {
        if (score == null) {
            return "New";
        }
        
        int scoreValue = score.intValue();
        
        if (scoreValue <= cold.getMax()) {
            return "Cold";
        } else if (scoreValue <= warm.getMax()) {
            return "Warm";
        } else {
            return "Hot";
        }
    }
    
    /**
     * Utility method to determine temperature category from integer score
     * 
     * @param score Temperature score (0-100)
     * @return Temperature category: "Cold", "Warm", or "Hot"
     */
    public String getTemperatureCategory(int score) {
        if (score <= cold.getMax()) {
            return "Cold";
        } else if (score <= warm.getMax()) {
            return "Warm";
        } else {
            return "Hot";
        }
    }
}