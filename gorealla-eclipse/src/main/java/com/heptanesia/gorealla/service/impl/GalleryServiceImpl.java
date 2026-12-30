package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.node.*;
import com.heptanesia.gorealla.dto.common.FileUploadResponseDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.GalleryService;
import com.heptanesia.gorealla.service.StorageService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class GalleryServiceImpl implements GalleryService {
    
    private static final Logger logger = LoggerFactory.getLogger(GalleryServiceImpl.class);
    
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;
    
    @Value("${app.upload.max-file-size:10485760}") // 10MB default
    private long maxFileSize;
    
    @Value("${app.base-url:http://localhost:8090}")
    private String baseUrl;
    
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
        "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );
    
    private static final Set<String> ALLOWED_VIDEO_TYPES = Set.of(
        "video/mp4", "video/mpeg", "video/quicktime", "video/x-msvideo", "video/webm"
    );
    
    private static final Set<String> ALLOWED_DOCUMENT_TYPES = Set.of(
        "application/pdf", "application/msword", 
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel", 
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );
    
    private static final Set<String> ALLOWED_AUDIO_TYPES = Set.of(
        "audio/mpeg", "audio/wav", "audio/mp3", "audio/ogg", "audio/webm"
    );
    
    @Autowired
    private NodeGalleryRepository nodeGalleryRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private StorageService storageService;
    
    @Override
    public byte[] convertTempPdfPageToImage(String tempFileName, int pageNumber, int width, int height, int dpi) {
        logger.info("Converting temporary PDF page {} to image: {}", pageNumber, tempFileName);
        
        try {
            // Use absolute path
            String mainUploadDir = new File(uploadDir).getAbsolutePath();
            String tempFilePath = mainUploadDir + File.separator + "temp" + File.separator + tempFileName;
            
            File tempFile = new File(tempFilePath);
            
            if (!tempFile.exists()) {
                logger.error("Temporary PDF file not found: {}", tempFilePath);
                return null;
            }
            
            // Load PDF document
            try (org.apache.pdfbox.pdmodel.PDDocument document = 
                 org.apache.pdfbox.pdmodel.PDDocument.load(tempFile)) {
                
                // Validate page number (1-based)
                if (pageNumber < 1 || pageNumber > document.getNumberOfPages()) {
                    logger.error("Invalid page number {} for PDF with {} pages", 
                               pageNumber, document.getNumberOfPages());
                    return null;
                }
                
                // Convert to 0-based index
                int pageIndex = pageNumber - 1;
                
                // Create PDFRenderer
                org.apache.pdfbox.rendering.PDFRenderer pdfRenderer = 
                    new org.apache.pdfbox.rendering.PDFRenderer(document);
                
                // Render page to BufferedImage
                java.awt.image.BufferedImage bufferedImage = 
                    pdfRenderer.renderImageWithDPI(pageIndex, dpi, 
                        org.apache.pdfbox.rendering.ImageType.RGB);
                
                // Resize if specific dimensions requested
                if (width > 0 && height > 0) {
                    java.awt.Image scaledImage = bufferedImage.getScaledInstance(
                        width, height, java.awt.Image.SCALE_SMOOTH);
                    
                    bufferedImage = new java.awt.image.BufferedImage(
                        width, height, java.awt.image.BufferedImage.TYPE_INT_RGB);
                    
                    java.awt.Graphics2D g2d = bufferedImage.createGraphics();
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, 
                                       java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2d.drawImage(scaledImage, 0, 0, null);
                    g2d.dispose();
                }
                
                // Convert BufferedImage to byte array (PNG format)
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                javax.imageio.ImageIO.write(bufferedImage, "PNG", baos);
                
                logger.info("Successfully converted temp PDF page {} to image", pageNumber);
                return baos.toByteArray();
                
            }
            
        } catch (Exception e) {
            logger.error("Error converting temporary PDF page to image: ", e);
            return null;
        }
    }
    
    @Override
    public Map<String, Object> getTempPdfInfo(String tempFileName) {
        logger.info("Getting temporary PDF info for: {}", tempFileName);
        
        Map<String, Object> info = new HashMap<>();
        
        try {
            // Use absolute path
            String mainUploadDir = new File(uploadDir).getAbsolutePath();
            String tempFilePath = mainUploadDir + File.separator + "temp" + File.separator + tempFileName;
            
            File tempFile = new File(tempFilePath);
            
            if (!tempFile.exists()) {
                logger.error("Temporary PDF file not found: {}", tempFilePath);
                return null;
            }
            
            try (org.apache.pdfbox.pdmodel.PDDocument document = 
                 org.apache.pdfbox.pdmodel.PDDocument.load(tempFile)) {
                
                info.put("totalPages", document.getNumberOfPages());
                
                // Get dimensions of first page
                if (document.getNumberOfPages() > 0) {
                    org.apache.pdfbox.pdmodel.PDPage firstPage = document.getPage(0);
                    org.apache.pdfbox.pdmodel.common.PDRectangle pageSize = firstPage.getMediaBox();
                    info.put("pageWidth", (int) pageSize.getWidth());
                    info.put("pageHeight", (int) pageSize.getHeight());
                }
                
                return info;
            }
            
        } catch (Exception e) {
            logger.error("Error extracting temporary PDF info: ", e);
            // Return default values
            info.put("totalPages", 1);
            info.put("pageWidth", 612);
            info.put("pageHeight", 792);
            return info;
        }
    }
    
    public String tempUploadPdf(MultipartFile file) throws IOException {
        // Use absolute path from the main upload directory
        String mainUploadDir = new File(uploadDir).getAbsolutePath();
        String tempUploadDir = mainUploadDir + File.separator + "temp" + File.separator;
        
        File directory = new File(tempUploadDir);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (!created) {
                throw new IOException("Failed to create temp directory: " + tempUploadDir);
            }
        }
        
        String uniqueFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        String absoluteFilePath = tempUploadDir + uniqueFileName;
        
        File destFile = new File(absoluteFilePath);
        file.transferTo(destFile);
        
        logger.info("PDF uploaded to temporary storage: {}", absoluteFilePath);
        
        // Return relative path for URL construction
        return "uploads/temp/" + uniqueFileName;
    }

    @Override
    public void deleteTempFile(String tempFileName) {
        try {
            // Use absolute path
            String mainUploadDir = new File(uploadDir).getAbsolutePath();
            String tempFilePath = mainUploadDir + File.separator + "temp" + File.separator + tempFileName;
            
            File file = new File(tempFilePath);
            if (file.exists()) {
                boolean deleted = file.delete();
                if (deleted) {
                    logger.info("Temporary file deleted: {}", tempFilePath);
                } else {
                    logger.warn("Failed to delete temporary file: {}", tempFilePath);
                }
            } else {
                logger.warn("Temporary file not found: {}", tempFilePath);
            }
        } catch (Exception e) {
            logger.error("Error deleting temp file: {}", e.getMessage());
        }
    }
    
    @Override
    public boolean isMediaOwner(String mediaId, String userId) {
        logger.info("Checking if user {} owns media {}", userId, mediaId);
        
        NodeGallery media = nodeGalleryRepository.findById(mediaId)
                .filter(NodeGallery::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Media", mediaId));
        
        return media.getInsertUser().equals(userId);
    }

    @Override
    public MediaDownloadDTO downloadMedia(String mediaId) {
        logger.info("Preparing media download for: {}", mediaId);
        
        NodeGallery media = nodeGalleryRepository.findById(mediaId)
                .filter(NodeGallery::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Media", mediaId));
        
        try {
            // Get file from storage
            Resource resource = storageService.loadFileAsResource(media.getFilePath());
            
            // Update download count
            // media.setDownloadCount(media.getDownloadCount() + 1);
            // nodeGalleryRepository.save(media);
            
            return new MediaDownloadDTO(
                resource,
                media.getFileName(),
                media.getMimeType(),
                media.getFileSize()
            );
        } catch (Exception e) {
            logger.error("Error downloading media: ", e);
            throw new ServerErrorException("Failed to download media");
        }
    }

    @Override
    public MediaStreamDTO streamMedia(String mediaId, String range) {
        logger.info("Streaming media: {} with range: {}", mediaId, range);
        
        NodeGallery media = nodeGalleryRepository.findById(mediaId)
                .filter(NodeGallery::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("Media", mediaId));
        
        try {
            Resource resource = storageService.loadFileAsResource(media.getFilePath());
            MediaStreamDTO streamDTO = new MediaStreamDTO(
                resource,
                media.getMimeType(),
                media.getFileSize()
            );
            
            // Handle range request for video streaming
            if (range != null && range.startsWith("bytes=")) {
                String[] ranges = range.substring(6).split("-");
                long rangeStart = Long.parseLong(ranges[0]);
                long rangeEnd = ranges.length > 1 && !ranges[1].isEmpty() ? 
                    Long.parseLong(ranges[1]) : media.getFileSize() - 1;
                
                long contentLength = rangeEnd - rangeStart + 1;
                streamDTO.setContentLength(contentLength);
                streamDTO.setContentRange(String.format("bytes %d-%d/%d", 
                    rangeStart, rangeEnd, media.getFileSize()));
            }
            
            return streamDTO;
        } catch (Exception e) {
            logger.error("Error streaming media: ", e);
            throw new ServerErrorException("Failed to stream media");
        }
    }
    
    // Media Upload and Management
    @Override
    public NodeGalleryDTO uploadMedia(MultipartFile file, UploadMediaRequest request) {
        logger.info("Uploading media for node: {}", request.getNodeId());
        
        // Validate node exists
        TreeNodes node = projectNodesRepository.findById(request.getNodeId())
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getNodeId()));
        
        // Validate file
        List<String> errors = validateMediaFile(file);
        if (!errors.isEmpty()) {
            throw new ValidationException("Invalid file: " + String.join(", ", errors));
        }
        
        // Process file upload
        FileUploadResponseDTO uploadResponse = processFileUpload(file, request.getNodeId());
        
        // Create gallery entry
        NodeGallery gallery = new NodeGallery();
        gallery.setNode(node);
        gallery.setMediaType(determineMediaType(file.getContentType()));
        gallery.setFileName(uploadResponse.getFileName());
        gallery.setOriginalFileName(file.getOriginalFilename());
        gallery.setFilePath(uploadResponse.getFilePath());
        gallery.setFileSize(file.getSize());
        gallery.setMimeType(file.getContentType());
        gallery.setCaption(request.getCaption());
        gallery.setMediaCategory(request.getMediaCategory());
        gallery.setThumbnailPath(uploadResponse.getThumbnailPath());
        gallery.setUploadedDate(LocalDateTime.now());
        gallery.setIsPublic(request.getIsPublic() != null ? request.getIsPublic() : true);
        gallery.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        gallery.setMetadata(request.getMetadata());
        // gallery.setMetadata(convertMapToJson(request.getMetadata()));
        
        NodeGallery savedGallery = nodeGalleryRepository.save(gallery);
        
        // Generate thumbnail for images
        if ("Image".equals(gallery.getMediaType())) {
            generateThumbnail(savedGallery.getRecCode());
        }
        
        return mapEntityToDto(savedGallery);
    }
    
    @Override
    public List<NodeGalleryDTO> uploadMultipleMedia(MultipartFile[] files, UploadMediaRequest request) {
        logger.info("Uploading {} files for node: {}", files.length, request.getNodeId());
        
        List<NodeGalleryDTO> uploadedMedia = new ArrayList<>();
        
        for (int i = 0; i < files.length; i++) {
            try {
                // Update sort order for each file
                request.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() + i : i);
                NodeGalleryDTO uploaded = uploadMedia(files[i], request);
                uploadedMedia.add(uploaded);
            } catch (Exception e) {
                logger.error("Failed to upload file {}: {}", files[i].getOriginalFilename(), e.getMessage());
                // Continue with other files
            }
        }
        
        return uploadedMedia;
    }
    
    @Override
    public NodeGalleryDTO updateMediaDetails(String mediaId, NodeGalleryDTO galleryDTO) {
        logger.info("Updating media details: {}", mediaId);
        
        NodeGallery gallery = getGalleryEntityById(mediaId);
        
        // Check permissions
        if (!canUserEditMedia(mediaId, getCurrentUserId())) {
            throw new BusinessException("You don't have permission to edit this media");
        }
        
        // Update allowed fields
        if (galleryDTO.getCaption() != null) {
            gallery.setCaption(galleryDTO.getCaption());
        }
        if (galleryDTO.getMediaCategory() != null) {
            gallery.setMediaCategory(galleryDTO.getMediaCategory());
        }
        if (galleryDTO.getIsPublic() != null) {
            gallery.setIsPublic(galleryDTO.getIsPublic());
        }
        if (galleryDTO.getSortOrder() != null) {
            gallery.setSortOrder(galleryDTO.getSortOrder());
        }
        if (galleryDTO.getMetadata() != null) {
            gallery.setMetadata(convertMapToJson(galleryDTO.getMetadata()));
        }
        
        NodeGallery updatedGallery = nodeGalleryRepository.save(gallery);
        return mapEntityToDto(updatedGallery);
    }
    
    @Override
    public NodeGalleryDTO getMediaById(String mediaId) {
        NodeGallery gallery = getGalleryEntityById(mediaId);
        return mapEntityToDto(gallery);
    }
    
    @Override
    public void deleteMedia(String mediaId) {
        logger.info("Deleting media: {}", mediaId);
        
        NodeGallery gallery = getGalleryEntityById(mediaId);
        
        // Check permissions
        if (!canUserDeleteMedia(mediaId, getCurrentUserId())) {
            throw new BusinessException("You don't have permission to delete this media");
        }
        
        // Delete physical files
        try {
            Path filePath = Paths.get(gallery.getFilePath());
            Files.deleteIfExists(filePath);
            
            if (gallery.getThumbnailPath() != null) {
                Path thumbnailPath = Paths.get(gallery.getThumbnailPath());
                Files.deleteIfExists(thumbnailPath);
            }
        } catch (IOException e) {
            logger.error("Error deleting files for media {}: {}", mediaId, e.getMessage());
        }
        
        // Soft delete the record
        gallery.setActiveFlag(false);
        nodeGalleryRepository.save(gallery);
    }
    
    // Media Queries
    @Override
    public Page<NodeGalleryDTO> getNodeGallery(String nodeId, Pageable pageable) {
        return nodeGalleryRepository.findByNodeRecCodeAndActiveFlagOrderBySortOrder(nodeId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeGalleryDTO> getNodeGalleryByType(String nodeId, String mediaType, Pageable pageable) {
        return nodeGalleryRepository.findByNodeRecCodeAndMediaTypeAndActiveFlagOrderBySortOrder(
                nodeId, mediaType, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeGalleryDTO> getNodeGalleryByCategory(String nodeId, String mediaCategory, Pageable pageable) {
        return nodeGalleryRepository.findByNodeRecCodeAndMediaCategoryAndActiveFlagOrderBySortOrder(
                nodeId, mediaCategory, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeGalleryDTO> getPublicGallery(String nodeId, Pageable pageable) {
        return nodeGalleryRepository.findByNodeRecCodeAndIsPublicAndActiveFlagOrderBySortOrder(
                nodeId, true, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeGalleryDTO> getUserUploads(String userId, Pageable pageable) {
        return nodeGalleryRepository.findByInsertUserAndActiveFlagOrderByUploadedDateDesc(userId, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    // Search and Filter
    @Override
    public Page<NodeGalleryDTO> searchGalleryByCaption(String nodeId, String searchTerm, Pageable pageable) {
        return nodeGalleryRepository.searchByCaption(nodeId, searchTerm, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<NodeGalleryDTO> getRecentUploads(List<String> nodeIds, int limit) {
        return nodeGalleryRepository.findRecentUploadsForNodes(nodeIds, PageRequest.of(0, limit))
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeGalleryDTO> getThumbnailsForCategory(String nodeId, String category, int limit) {
        return nodeGalleryRepository.getThumbnailsForCategory(nodeId, category, PageRequest.of(0, limit))
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Gallery Organization
    @Override
    public void updateMediaOrder(String nodeId, List<String> mediaIds) {
        logger.info("Updating media order for node: {}", nodeId);
        
        for (int i = 0; i < mediaIds.size(); i++) {
            NodeGallery gallery = getGalleryEntityById(mediaIds.get(i));
            if (gallery.getNode().getRecCode().equals(nodeId)) {
                gallery.setSortOrder(i);
                nodeGalleryRepository.save(gallery);
            }
        }
    }
    
    @Override
    public void moveMediaToCategory(String mediaId, String newCategory) {
        logger.info("Moving media {} to category {}", mediaId, newCategory);
        
        NodeGallery gallery = getGalleryEntityById(mediaId);
        gallery.setMediaCategory(newCategory);
        nodeGalleryRepository.save(gallery);
    }
    
    @Override
    public void bulkUpdateMediaCategory(List<String> mediaIds, String category) {
        logger.info("Bulk updating {} media items to category {}", mediaIds.size(), category);
        
        for (String mediaId : mediaIds) {
            try {
                moveMediaToCategory(mediaId, category);
            } catch (Exception e) {
                logger.error("Failed to update media {}: {}", mediaId, e.getMessage());
            }
        }
    }
    
    // Media Access Control
    @Override
    public void makeMediaPublic(String mediaId) {
        logger.info("Making media {} public", mediaId);
        
        NodeGallery gallery = getGalleryEntityById(mediaId);
        
        if (!gallery.getInsertUser().equals(getCurrentUserId())) {
            throw new BusinessException("Only the uploader can change media visibility");
        }
        
        gallery.setIsPublic(true);
        nodeGalleryRepository.save(gallery);
    }
    
    @Override
    public void makeMediaPrivate(String mediaId) {
        logger.info("Making media {} private", mediaId);
        
        NodeGallery gallery = getGalleryEntityById(mediaId);
        
        if (!gallery.getInsertUser().equals(getCurrentUserId())) {
            throw new BusinessException("Only the uploader can change media visibility");
        }
        
        gallery.setIsPublic(false);
        nodeGalleryRepository.save(gallery);
    }
    
    @Override
    public void bulkUpdateMediaVisibility(List<String> mediaIds, boolean isPublic) {
        logger.info("Bulk updating visibility for {} media items", mediaIds.size());
        
        for (String mediaId : mediaIds) {
            try {
                if (isPublic) {
                    makeMediaPublic(mediaId);
                } else {
                    makeMediaPrivate(mediaId);
                }
            } catch (Exception e) {
                logger.error("Failed to update visibility for media {}: {}", mediaId, e.getMessage());
            }
        }
    }
    
    // File Operations
    @Override
    public FileUploadResponseDTO processFileUpload(MultipartFile file, String nodeId) {
        try {
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;
            
            // Create directory structure: uploads/nodeId/yyyy/MM/
            LocalDateTime now = LocalDateTime.now();
            String relativePath = String.format("%s/%d/%02d/", 
                    nodeId, now.getYear(), now.getMonthValue());
            
            Path uploadPath = Paths.get(uploadDir, relativePath);
            Files.createDirectories(uploadPath);
            
            // Save file
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);
            
            FileUploadResponseDTO response = new FileUploadResponseDTO();
            response.setFileId(UUID.randomUUID().toString());
            response.setFileName(fileName);
            response.setOriginalFileName(originalFilename);
            response.setFileSize(file.getSize());
            response.setMimeType(file.getContentType());
            response.setFilePath(filePath.toString());
            response.setUploadedDate(now);
            
            return response;
            
        } catch (IOException e) {
            throw new BusinessException("Failed to upload file: " + e.getMessage());
        }
    }
    
    @Override
    public void generateThumbnail(String mediaId) {
        // TODO: Implement thumbnail generation using image processing library
        logger.info("Thumbnail generation for media {} - implementation pending", mediaId);
    }
    
    @Override
    public String getMediaUrl(String mediaId) {
        @SuppressWarnings("unused")
		NodeGallery gallery = getGalleryEntityById(mediaId);
        return String.format("%s/api/v1/gallery/media/%s", baseUrl, mediaId);
    }
    
    @Override
    public String getThumbnailUrl(String mediaId) {
        NodeGallery gallery = getGalleryEntityById(mediaId);
        if (gallery.getThumbnailPath() != null) {
            return String.format("%s/api/v1/gallery/thumbnail/%s", baseUrl, mediaId);
        }
        return null;
    }
    
    // Gallery Statistics
    @Override
    public GallerySummaryDTO getGallerySummary(String nodeId) {
        GallerySummaryDTO summary = new GallerySummaryDTO();
        summary.setNodeId(nodeId);
        
        TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        summary.setNodeName(node.getNodeName());
        
        // Get counts by type
        Map<String, Long> typeCounts = getMediaCountByType(nodeId);
        summary.setImageCount(typeCounts.getOrDefault("Image", 0L).intValue());
        summary.setVideoCount(typeCounts.getOrDefault("Video", 0L).intValue());
        summary.setDocumentCount(typeCounts.getOrDefault("Document", 0L).intValue());
        
        int totalCount = summary.getImageCount() + summary.getVideoCount() + 
                        summary.getDocumentCount() + 
                        typeCounts.getOrDefault("Audio", 0L).intValue();
        summary.setTotalMediaCount(totalCount);
        
        // Get total file size
        summary.setTotalFileSize(getTotalFileSize(nodeId));
        
        // Get category summaries
        List<GallerySummaryDTO.MediaCategorySummary> categorySummaries = new ArrayList<>();
        Map<String, Long> categoryCounts = getMediaCountByCategory(nodeId);
        
        for (Map.Entry<String, Long> entry : categoryCounts.entrySet()) {
            GallerySummaryDTO.MediaCategorySummary catSummary = new GallerySummaryDTO.MediaCategorySummary();
            catSummary.setCategory(entry.getKey());
            catSummary.setCount(entry.getValue().intValue());
            
            // Get thumbnail URLs for this category (max 3)
            List<String> thumbnailUrls = getThumbnailsForCategory(nodeId, entry.getKey(), 3)
                    .stream()
                    .map(dto -> dto.getThumbnailUrl() != null ? dto.getThumbnailUrl() : dto.getFileUrl())
                    .collect(Collectors.toList());
            catSummary.setThumbnailUrls(thumbnailUrls);
            
            categorySummaries.add(catSummary);
        }
        
        summary.setCategorySummaries(categorySummaries);
        
        return summary;
    }
    
    @Override
    public Map<String, Long> getMediaCountByType(String nodeId) {
        List<Object[]> counts = nodeGalleryRepository.countByMediaTypeForNode(nodeId);
        return counts.stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
    }
    
    @Override
    public Map<String, Long> getMediaCountByCategory(String nodeId) {
        List<Object[]> counts = nodeGalleryRepository.countByMediaCategoryForNode(nodeId);
        return counts.stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
    }
    
    @Override
    public Long getTotalFileSize(String nodeId) {
        Long totalSize = nodeGalleryRepository.getTotalFileSizeForNode(nodeId);
        return totalSize != null ? totalSize : 0L;
    }
    
    @Override
    public Map<String, Object> getUploadStatistics(String nodeId, int days) {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        
        List<NodeGallery> recentUploads = nodeGalleryRepository
                .findByNodeRecCodeAndActiveFlagOrderBySortOrder(nodeId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(g -> g.getUploadedDate().isAfter(startDate))
                .collect(Collectors.toList());
        
        stats.put("totalUploads", recentUploads.size());
        stats.put("periodDays", days);
        
        // Daily breakdown
        Map<String, Long> dailyUploads = recentUploads.stream()
                .collect(Collectors.groupingBy(
                        g -> g.getUploadedDate().toLocalDate().toString(),
                        Collectors.counting()
                ));
        stats.put("dailyUploads", dailyUploads);
        
        // By type
        Map<String, Long> uploadsByType = recentUploads.stream()
                .collect(Collectors.groupingBy(NodeGallery::getMediaType, Collectors.counting()));
        stats.put("uploadsByType", uploadsByType);
        
        // By user
        Map<String, Long> uploadsByUser = recentUploads.stream()
                .collect(Collectors.groupingBy(NodeGallery::getInsertUser, Collectors.counting()));
        stats.put("topUploaders", uploadsByUser.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                )));
        
        return stats;
    }
    
    // Bulk Operations
    @Override
    public void deleteNodeGallery(String nodeId) {
        logger.info("Deleting all gallery items for node: {}", nodeId);
        
        List<NodeGallery> galleries = nodeGalleryRepository
                .findByNodeRecCodeAndActiveFlagOrderBySortOrder(nodeId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();
        
        for (NodeGallery gallery : galleries) {
            try {
                deleteMedia(gallery.getRecCode());
            } catch (Exception e) {
                logger.error("Failed to delete media {}: {}", gallery.getRecCode(), e.getMessage());
            }
        }
    }
    
    @Override
    public void archiveOldMedia(String nodeId, int daysOld) {
        logger.info("Archiving media older than {} days for node: {}", daysOld, nodeId);
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        
        List<NodeGallery> oldMedia = nodeGalleryRepository
                .findByNodeRecCodeAndActiveFlagOrderBySortOrder(nodeId, true, 
                        PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .filter(g -> g.getUploadedDate().isBefore(cutoffDate))
                .collect(Collectors.toList());
        
        for (NodeGallery gallery : oldMedia) {
            gallery.setActiveFlag(false);
            nodeGalleryRepository.save(gallery);
        }
    }
    
    @Override
    public List<NodeGalleryDTO> exportNodeGallery(String nodeId) {
        return nodeGalleryRepository.findByNodeRecCodeAndActiveFlagOrderBySortOrder(
                nodeId, true, PageRequest.of(0, Integer.MAX_VALUE))
                .getContent()
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void importGalleryFromZip(String nodeId, MultipartFile zipFile) {
        // TODO: Implement zip file import functionality
        logger.info("Gallery import from ZIP for node {} - implementation pending", nodeId);
        throw new BusinessException("Gallery import functionality not yet implemented");
    }
    
    // Media Processing
    @Override
    public void extractMetadata(String mediaId) {
        // TODO: Implement metadata extraction based on media type
        logger.info("Metadata extraction for media {} - implementation pending", mediaId);
    }
    
    @Override
    public Map<String, Object> getMediaMetadata(String mediaId) {
        NodeGallery gallery = getGalleryEntityById(mediaId);
        return convertJsonToMap(gallery.getMetadata());
    }
    
    @Override
    public void updateMediaMetadata(String mediaId, Map<String, Object> metadata) {
        logger.info("Updating metadata for media: {}", mediaId);
        
        NodeGallery gallery = getGalleryEntityById(mediaId);
        
        // Merge with existing metadata
        // Map<String, Object> existingMetadata = convertJsonToMap(gallery.getMetadata());
        Map<String, Object> existingMetadata = new HashMap<>();
        existingMetadata.putAll(metadata);
        
        gallery.setMetadata(convertMapToJson(existingMetadata));
        nodeGalleryRepository.save(gallery);
    }
    
    // Validation
    @Override
    public boolean isValidMediaType(String mimeType) {
        return ALLOWED_IMAGE_TYPES.contains(mimeType) ||
               ALLOWED_VIDEO_TYPES.contains(mimeType) ||
               ALLOWED_DOCUMENT_TYPES.contains(mimeType) ||
               ALLOWED_AUDIO_TYPES.contains(mimeType);
    }
    
    @Override
    public boolean isFileSizeAllowed(long fileSize) {
        return fileSize <= maxFileSize;
    }
    
    @Override
    public List<String> validateMediaFile(MultipartFile file) {
        List<String> errors = new ArrayList<>();
        
        if (file == null || file.isEmpty()) {
            errors.add("File is empty");
            return errors;
        }
        
        if (!isValidMediaType(file.getContentType())) {
            errors.add("File type not allowed: " + file.getContentType());
        }
        
        if (!isFileSizeAllowed(file.getSize())) {
            errors.add("File size exceeds maximum allowed size of " + maxFileSize + " bytes");
        }
        
        return errors;
    }
    
    @Override
    public boolean canUserDeleteMedia(String mediaId, String userId) {
        NodeGallery gallery = getGalleryEntityById(mediaId);
        
        // User can delete their own uploads or if they are admin
        if (gallery.getInsertUser().equals(userId)) {
            return true;
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        return "Admin".equals(user.getUserRole());
    }
    
    // Add these implementation methods to GalleryServiceImpl class

    // Hierarchical Gallery Queries Implementation
    @Override
    public Page<NodeGalleryDTO> getHierarchicalGallery(String nodeId, Integer depth, String mediaType, 
                                                       String mediaCategory, Pageable pageable) {
        logger.info("Getting hierarchical gallery for node: {}, depth: {}, mediaType: {}, mediaCategory: {}", 
                    nodeId, depth, mediaType, mediaCategory);
        
        // Validate that the node exists
        @SuppressWarnings("unused")
		TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        
        return nodeGalleryRepository.findGalleryByNodeAndDescendants(nodeId, depth, mediaType, mediaCategory, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<NodeGalleryDTO> getHierarchicalGalleryWithDateRange(String nodeId, Integer depth, String mediaType, 
                                                                   String mediaCategory, java.sql.Timestamp startDate, 
                                                                   java.sql.Timestamp endDate, Pageable pageable) {
        logger.info("Getting hierarchical gallery with date range for node: {}, depth: {}, from: {} to: {}", 
                    nodeId, depth, startDate, endDate);
        
        // Validate that the node exists
        @SuppressWarnings("unused")
		TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        
        return nodeGalleryRepository.findGalleryByNodeAndDescendantsWithDateRange(
                nodeId, depth, mediaType, mediaCategory, startDate, endDate, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<NodeHierarchyDTO> getNodeHierarchyWithMediaCount(String nodeId, Integer depth, String mediaType, 
                                                                String mediaCategory) {
        logger.info("Getting node hierarchy with media count for node: {}, depth: {}", nodeId, depth);
        
        // Validate that the node exists
        @SuppressWarnings("unused")
		TreeNodes node = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        
        List<Object[]> results = nodeGalleryRepository.getNodeHierarchyWithMediaCount(nodeId, depth, mediaType, mediaCategory);
        
        return results.stream()
                .map(this::mapToNodeHierarchyDTO)
                .collect(Collectors.toList());
    }
    
    // Helper method to map Object[] to NodeHierarchyDTO
    private NodeHierarchyDTO mapToNodeHierarchyDTO(Object[] result) {
        NodeHierarchyDTO dto = new NodeHierarchyDTO();
        dto.setNodeId((String) result[0]);
        dto.setNodeName((String) result[1]);
        
        // Parse TreePath JSON
        String treePathJson = (String) result[2];
        if (treePathJson != null && !treePathJson.trim().isEmpty()) {
            try {
                List<Map<String, Object>> treePath = objectMapper.readValue(treePathJson, 
                        new TypeReference<List<Map<String, Object>>>() {});
                dto.setTreePath(treePath);
            } catch (JsonProcessingException e) {
                logger.warn("Failed to parse TreePath JSON for node {}: {}", dto.getNodeId(), e.getMessage());
                dto.setTreePath(new ArrayList<>());
            }
        } else {
            dto.setTreePath(new ArrayList<>());
        }
        
        dto.setTreeLevel(result[3] != null ? ((Number) result[3]).intValue() : 0);
        dto.setMediaCount(result[4] != null ? ((Number) result[4]).longValue() : 0L);
        
        return dto;
    }
    
    // Additional convenience methods for common use cases
    
    /**
     * Get all media for a node and its immediate children only
     */
    public Page<NodeGalleryDTO> getNodeAndChildrenGallery(String nodeId, Pageable pageable) {
        return getHierarchicalGallery(nodeId, 1, null, null, pageable);
    }
    
    /**
     * Get all media for a node and all its descendants
     */
    public Page<NodeGalleryDTO> getNodeAndAllDescendantsGallery(String nodeId, Pageable pageable) {
        return getHierarchicalGallery(nodeId, -1, null, null, pageable);
    }
    
    /**
     * Get only the node's own media (no descendants)
     */
    public Page<NodeGalleryDTO> getNodeOnlyGallery(String nodeId, Pageable pageable) {
        return getHierarchicalGallery(nodeId, 0, null, null, pageable);
    }
    
    /**
     * Get images only for a node and its descendants
     */
    public Page<NodeGalleryDTO> getHierarchicalImages(String nodeId, Integer depth, Pageable pageable) {
        return getHierarchicalGallery(nodeId, depth, "Image", null, pageable);
    }
    
    /**
     * Get progress category media for a node hierarchy
     */
    public Page<NodeGalleryDTO> getHierarchicalProgressMedia(String nodeId, Integer depth, Pageable pageable) {
        return getHierarchicalGallery(nodeId, depth, null, "Progress", pageable);
    }
    
    /**
     * Get recent media uploads for a node hierarchy (last 30 days)
     */
    public Page<NodeGalleryDTO> getRecentHierarchicalUploads(String nodeId, Integer depth, Pageable pageable) {
        java.sql.Timestamp thirtyDaysAgo = java.sql.Timestamp.valueOf(LocalDateTime.now().minusDays(30));
        java.sql.Timestamp now = java.sql.Timestamp.valueOf(LocalDateTime.now());
        
        return getHierarchicalGalleryWithDateRange(nodeId, depth, null, null, thirtyDaysAgo, now, pageable);
    }
    
    /**
     * Get hierarchical gallery summary with statistics
     */
    public HierarchicalGallerySummaryDTO getHierarchicalGallerySummary(String nodeId, Integer depth) {
        logger.info("Getting hierarchical gallery summary for node: {}, depth: {}", nodeId, depth);
        
        // Validate that the node exists
        TreeNodes rootNode = projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        
        HierarchicalGallerySummaryDTO summary = new HierarchicalGallerySummaryDTO();
        summary.setRootNodeId(nodeId);
        summary.setRootNodeName(rootNode.getNodeName());
        summary.setDepth(depth);
        
        // Get node hierarchy with media counts
        List<NodeHierarchyDTO> hierarchy = getNodeHierarchyWithMediaCount(nodeId, depth, null, null);
        summary.setNodeHierarchy(hierarchy);
        
        // Calculate total statistics
        long totalMediaCount = hierarchy.stream().mapToLong(NodeHierarchyDTO::getMediaCount).sum();
        summary.setTotalMediaCount(totalMediaCount);
        
        // Get media counts by type across all nodes
        Map<String, Long> totalMediaByType = new HashMap<>();
        Map<String, Long> totalMediaByCategory = new HashMap<>();
        
        for (NodeHierarchyDTO nodeHierarchy : hierarchy) {
            if (nodeHierarchy.getMediaCount() > 0) {
                // Get detailed counts for this node
                Map<String, Long> nodeMediaByType = getMediaCountByType(nodeHierarchy.getNodeId());
                Map<String, Long> nodeMediaByCategory = getMediaCountByCategory(nodeHierarchy.getNodeId());
                
                // Aggregate counts
                nodeMediaByType.forEach((type, count) -> 
                    totalMediaByType.merge(type, count, Long::sum));
                nodeMediaByCategory.forEach((category, count) -> 
                    totalMediaByCategory.merge(category, count, Long::sum));
            }
        }
        
        summary.setMediaCountByType(totalMediaByType);
        summary.setMediaCountByCategory(totalMediaByCategory);
        
        // Set individual counts for quick access
        summary.setTotalImageCount(totalMediaByType.getOrDefault("Image", 0L));
        summary.setTotalVideoCount(totalMediaByType.getOrDefault("Video", 0L));
        summary.setTotalDocumentCount(totalMediaByType.getOrDefault("Document", 0L));
        summary.setTotalAudioCount(totalMediaByType.getOrDefault("Audio", 0L));
        
        return summary;
    }
    
    // Helper methods
    private NodeGallery getGalleryEntityById(String mediaId) {
        return nodeGalleryRepository.findById(mediaId)
                .filter(NodeGallery::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeGallery", mediaId));
    }
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
            	CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
                // HITS 20250827
                // return authentication.getName();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    private boolean canUserEditMedia(String mediaId, String userId) {
        NodeGallery gallery = getGalleryEntityById(mediaId);
        
        // User can edit their own uploads or if they are admin
        if (gallery.getInsertUser().equals(userId)) {
            return true;
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        return "Admin".equals(user.getUserRole());
    }
    
    private String determineMediaType(String mimeType) {
        if (ALLOWED_IMAGE_TYPES.contains(mimeType)) {
            return "Image";
        } else if (ALLOWED_VIDEO_TYPES.contains(mimeType)) {
            return "Video";
        } else if (ALLOWED_DOCUMENT_TYPES.contains(mimeType)) {
            return "Document";
        } else if (ALLOWED_AUDIO_TYPES.contains(mimeType)) {
            return "Audio";
        }
        return "Document"; // Default
    }
    
    private NodeGalleryDTO mapEntityToDto(NodeGallery entity) {
        NodeGalleryDTO dto = new NodeGalleryDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setNodeId(entity.getNode().getRecCode());
        dto.setNodeName(entity.getNode().getNodeName());
        dto.setMediaType(entity.getMediaType());
        dto.setFileName(entity.getFileName());
        dto.setOriginalFileName(entity.getOriginalFileName());
        dto.setFilePath(entity.getFilePath());
        dto.setFileSize(entity.getFileSize());
        dto.setMimeType(entity.getMimeType());
        dto.setCaption(entity.getCaption());
        dto.setMediaCategory(entity.getMediaCategory());
        dto.setThumbnailPath(entity.getThumbnailPath());
        dto.setUploadedDate(entity.getUploadedDate());
        dto.setIsPublic(entity.getIsPublic());
        dto.setSortOrder(entity.getSortOrder());
        dto.setMetadata(convertJsonToMap(entity.getMetadata()));
        
        // Set URLs
        dto.setFileUrl(getMediaUrl(entity.getRecCode()));
        dto.setThumbnailUrl(getThumbnailUrl(entity.getRecCode()));
        
        // Set uploader name
        User uploader = userRepository.findById(entity.getInsertUser()).orElse(null);
        if (uploader != null) {
            dto.setUploadedByName(uploader.getShortName());
        }
        
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
    
    private String convertMapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            logger.error("Error converting map to JSON: {}", e.getMessage());
            return null;
        }
    }
    
    private Map<String, Object> convertJsonToMap(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to map: {}", e.getMessage());
            return new HashMap<>();
        }
    }
}