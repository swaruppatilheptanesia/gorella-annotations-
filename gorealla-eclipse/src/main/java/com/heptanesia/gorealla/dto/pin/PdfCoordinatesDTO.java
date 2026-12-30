package com.heptanesia.gorealla.dto.pin;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PdfCoordinatesDTO {
    
    public BigDecimal getCanvasX() {
		return canvasX;
	}

	public void setCanvasX(BigDecimal canvasX) {
		this.canvasX = canvasX;
	}

	public BigDecimal getCanvasY() {
		return canvasY;
	}

	public void setCanvasY(BigDecimal canvasY) {
		this.canvasY = canvasY;
	}

	public BigDecimal getNormalizedX() {
		return normalizedX;
	}

	public void setNormalizedX(BigDecimal normalizedX) {
		this.normalizedX = normalizedX;
	}

	public BigDecimal getNormalizedY() {
		return normalizedY;
	}

	public void setNormalizedY(BigDecimal normalizedY) {
		this.normalizedY = normalizedY;
	}

	public BigDecimal getPercentageX() {
		return percentageX;
	}

	public void setPercentageX(BigDecimal percentageX) {
		this.percentageX = percentageX;
	}

	public BigDecimal getPercentageY() {
		return percentageY;
	}

	public void setPercentageY(BigDecimal percentageY) {
		this.percentageY = percentageY;
	}

	public Integer getPage() {
		return page;
	}

	public void setPage(Integer page) {
		this.page = page;
	}

	public Integer getImageWidth() {
		return imageWidth;
	}

	public void setImageWidth(Integer imageWidth) {
		this.imageWidth = imageWidth;
	}

	public Integer getImageHeight() {
		return imageHeight;
	}

	public void setImageHeight(Integer imageHeight) {
		this.imageHeight = imageHeight;
	}

	public BigDecimal getZoomLevel() {
		return zoomLevel;
	}

	public void setZoomLevel(BigDecimal zoomLevel) {
		this.zoomLevel = zoomLevel;
	}

	// Canvas coordinates (Fabric.js native)
    @NotNull(message = "Canvas X coordinate is required")
    @DecimalMin(value = "0.0", message = "Canvas X coordinate must be non-negative")
    private BigDecimal canvasX;
    
    @NotNull(message = "Canvas Y coordinate is required")
    @DecimalMin(value = "0.0", message = "Canvas Y coordinate must be non-negative")
    private BigDecimal canvasY;
    
    // Normalized coordinates (0.0 to 1.0 relative to image)
    @NotNull(message = "Normalized X coordinate is required")
    @DecimalMin(value = "0.0", message = "Normalized X must be between 0 and 1")
    @DecimalMax(value = "1.0", message = "Normalized X must be between 0 and 1")
    private BigDecimal normalizedX;
    
    @NotNull(message = "Normalized Y coordinate is required")
    @DecimalMin(value = "0.0", message = "Normalized Y must be between 0 and 1")
    @DecimalMax(value = "1.0", message = "Normalized Y must be between 0 and 1")
    private BigDecimal normalizedY;
    
    // Percentage coordinates (0.0 to 100.0)
    @DecimalMin(value = "0.0", message = "Percentage X must be between 0 and 100")
    @DecimalMax(value = "100.0", message = "Percentage X must be between 0 and 100")
    private BigDecimal percentageX;
    
    @DecimalMin(value = "0.0", message = "Percentage Y must be between 0 and 100")
    @DecimalMax(value = "100.0", message = "Percentage Y must be between 0 and 100")
    private BigDecimal percentageY;
    
    @NotNull(message = "Page number is required")
    @Min(value = 1, message = "Page number must be at least 1")
    private Integer page;
    
    // Image context for coordinate validation and conversion
	private Integer imageWidth;
    
    private Integer imageHeight;
    
    // Zoom context (optional, for future use)
    private BigDecimal zoomLevel;
    
    // Constructors
    public PdfCoordinatesDTO() {}
    
    public PdfCoordinatesDTO(BigDecimal canvasX, BigDecimal canvasY, BigDecimal normalizedX, 
                           BigDecimal normalizedY, Integer page) {
        this.canvasX = canvasX;
        this.canvasY = canvasY;
        this.normalizedX = normalizedX;
        this.normalizedY = normalizedY;
        this.page = page;
        
        // Calculate percentages
        this.percentageX = normalizedX.multiply(new BigDecimal("100"));
        this.percentageY = normalizedY.multiply(new BigDecimal("100"));
    }
    
    // Getters and Setters - ADD ALL
    // ... (standard getters/setters for all fields)
}