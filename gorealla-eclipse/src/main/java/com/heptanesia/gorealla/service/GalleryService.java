package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.node.*;
import com.heptanesia.gorealla.dto.node.GallerySummaryDTO;
import com.heptanesia.gorealla.dto.common.FileUploadResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface GalleryService {
    
	// temp file
	String tempUploadPdf(MultipartFile file) throws IOException;
	void deleteTempFile(String tempFileName);
	/**
	 * Convert temporary PDF page to image
	 */
	byte[] convertTempPdfPageToImage(String tempFileName, int pageNumber, int width, int height, int dpi);
	Map<String, Object> getTempPdfInfo(String tempFileName);
	
    // Media Upload and Management
    NodeGalleryDTO uploadMedia(MultipartFile file, UploadMediaRequest request);
    List<NodeGalleryDTO> uploadMultipleMedia(MultipartFile[] files, UploadMediaRequest request);
    NodeGalleryDTO updateMediaDetails(String mediaId, NodeGalleryDTO galleryDTO);
    NodeGalleryDTO getMediaById(String mediaId);
    void deleteMedia(String mediaId);
    
    // Media Queries
    Page<NodeGalleryDTO> getNodeGallery(String nodeId, Pageable pageable);
    Page<NodeGalleryDTO> getNodeGalleryByType(String nodeId, String mediaType, Pageable pageable);
    Page<NodeGalleryDTO> getNodeGalleryByCategory(String nodeId, String mediaCategory, Pageable pageable);
    Page<NodeGalleryDTO> getPublicGallery(String nodeId, Pageable pageable);
    Page<NodeGalleryDTO> getUserUploads(String userId, Pageable pageable);
    
    // Search and Filter
    Page<NodeGalleryDTO> searchGalleryByCaption(String nodeId, String searchTerm, Pageable pageable);
    List<NodeGalleryDTO> getRecentUploads(List<String> nodeIds, int limit);
    List<NodeGalleryDTO> getThumbnailsForCategory(String nodeId, String category, int limit);
    
    // Gallery Organization
    void updateMediaOrder(String nodeId, List<String> mediaIds);
    void moveMediaToCategory(String mediaId, String newCategory);
    void bulkUpdateMediaCategory(List<String> mediaIds, String category);
    
    // Media Access Control
    void makeMediaPublic(String mediaId);
    void makeMediaPrivate(String mediaId);
    void bulkUpdateMediaVisibility(List<String> mediaIds, boolean isPublic);
    
    // File Operations
    FileUploadResponseDTO processFileUpload(MultipartFile file, String nodeId);
    void generateThumbnail(String mediaId);
    String getMediaUrl(String mediaId);
    String getThumbnailUrl(String mediaId);
    
    // Gallery Statistics
    GallerySummaryDTO getGallerySummary(String nodeId);
    Map<String, Long> getMediaCountByType(String nodeId);
    Map<String, Long> getMediaCountByCategory(String nodeId);
    Long getTotalFileSize(String nodeId);
    Map<String, Object> getUploadStatistics(String nodeId, int days);
    
    // Bulk Operations
    void deleteNodeGallery(String nodeId);
    void archiveOldMedia(String nodeId, int daysOld);
    List<NodeGalleryDTO> exportNodeGallery(String nodeId);
    void importGalleryFromZip(String nodeId, MultipartFile zipFile);
    
    // Media Processing
    void extractMetadata(String mediaId);
    Map<String, Object> getMediaMetadata(String mediaId);
    void updateMediaMetadata(String mediaId, Map<String, Object> metadata);
    
    // Validation
    boolean isValidMediaType(String mimeType);
    boolean isFileSizeAllowed(long fileSize);
    List<String> validateMediaFile(MultipartFile file);
    boolean canUserDeleteMedia(String mediaId, String userId);
	boolean isMediaOwner(String mediaId, String userId);
	MediaDownloadDTO downloadMedia(String mediaId);
	MediaStreamDTO streamMedia(String mediaId, String range);
	

	// Hierarchical Gallery Queries
	Page<NodeGalleryDTO> getHierarchicalGallery(String nodeId, Integer depth, String mediaType, String mediaCategory, Pageable pageable);
	Page<NodeGalleryDTO> getHierarchicalGalleryWithDateRange(String nodeId, Integer depth, String mediaType, String mediaCategory, 
	                                                         java.sql.Timestamp startDate, java.sql.Timestamp endDate, Pageable pageable);
	List<NodeHierarchyDTO> getNodeHierarchyWithMediaCount(String nodeId, Integer depth, String mediaType, String mediaCategory);

	// Convenience methods for common use cases
	Page<NodeGalleryDTO> getNodeAndChildrenGallery(String nodeId, Pageable pageable);
	Page<NodeGalleryDTO> getNodeAndAllDescendantsGallery(String nodeId, Pageable pageable);
	Page<NodeGalleryDTO> getNodeOnlyGallery(String nodeId, Pageable pageable);
	Page<NodeGalleryDTO> getHierarchicalImages(String nodeId, Integer depth, Pageable pageable);
	Page<NodeGalleryDTO> getHierarchicalProgressMedia(String nodeId, Integer depth, Pageable pageable);
	Page<NodeGalleryDTO> getRecentHierarchicalUploads(String nodeId, Integer depth, Pageable pageable);

	// Summary method
	HierarchicalGallerySummaryDTO getHierarchicalGallerySummary(String nodeId, Integer depth);
}