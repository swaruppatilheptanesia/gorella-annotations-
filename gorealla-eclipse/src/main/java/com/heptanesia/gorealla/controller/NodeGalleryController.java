package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.node.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.GalleryService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/gallery")
public class NodeGalleryController {
    
    private static final Logger logger = LoggerFactory.getLogger(NodeGalleryController.class);
    
    private final GalleryService galleryService;
    private final ApiResponseBuilder responseBuilder;
    
    @Value("${cors.allowed-origins:*}")
    private String allowedOrigins;

    public NodeGalleryController(GalleryService galleryService, 
                                ApiResponseBuilder responseBuilder) {
        this.galleryService = galleryService;
        this.responseBuilder = responseBuilder;
    }
    
    @PostMapping("/temp-upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> tempUploadPdf(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest httpRequest) {
        
        logger.info("Uploading PDF to temporary storage: {}", file.getOriginalFilename());
        
        try {
            String tempFilePath = galleryService.tempUploadPdf(file);
            
            // Extract just the filename from the path
            String tempFileName = tempFilePath.substring(tempFilePath.lastIndexOf('/') + 1);
            if (tempFileName.contains("\\")) {
                tempFileName = tempFileName.substring(tempFileName.lastIndexOf('\\') + 1);
            }
            
            Map<String, String> response = new HashMap<>();
            response.put("tempFileUrl", tempFilePath);
            response.put("fileName", file.getOriginalFilename());
            response.put("tempFileName", tempFileName);
            
            return ResponseEntity.ok(
                responseBuilder.success("PDF uploaded to temporary storage", response)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error uploading temporary PDF: ", e);
            throw new ServerErrorException("Failed to upload temporary PDF");
        }
    }

    @DeleteMapping("/temp-upload/{tempFileName}")
    public ResponseEntity<?> deleteTempFile(@PathVariable String tempFileName) {
        try {
            galleryService.deleteTempFile(tempFileName);
            return ResponseEntity.ok("Temporary file deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting temporary file: " + e.getMessage());
        }
    }
    
    /**
     * Get PDF information (page count, dimensions)
     */
    @GetMapping("/media/{mediaId}/pdf/info")
    public ResponseEntity<Map<String, Object>> getPdfInfo(
            @PathVariable String mediaId,
            HttpServletRequest request) {
        
        logger.info("Getting PDF info for media: {}", mediaId);
        
        try {
            // Get media details
            NodeGalleryDTO media = galleryService.getMediaById(mediaId);
            
            // Verify it's a PDF
            if (!isPdfFile(media)) {
                return ResponseEntity.badRequest().build();
            }
            
            // Check permissions
            boolean isPublic = media.getIsPublic() == null || media.getIsPublic();
            if (!isPublic && !isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            // Get PDF info using PDFBox
            MediaDownloadDTO downloadData = galleryService.downloadMedia(mediaId);
            Map<String, Object> pdfInfo = extractPdfInfo(downloadData.getResource().getInputStream());
            
            return ResponseEntity.ok(pdfInfo);
            
        } catch (Exception e) {
            logger.error("Error getting PDF info: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get temporary PDF information (page count, dimensions)
     */
    @GetMapping("/temp/{tempFileName}/pdf/info")
    public ResponseEntity<Map<String, Object>> getTempPdfInfo(
            @PathVariable String tempFileName,
            HttpServletRequest request) {
        
        logger.info("Getting temporary PDF info for file: {}", tempFileName);
        
        try {
            Map<String, Object> pdfInfo = galleryService.getTempPdfInfo(tempFileName);
            
            if (pdfInfo == null) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(pdfInfo);
            
        } catch (Exception e) {
            logger.error("Error getting temporary PDF info: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Extract PDF information using PDFBox
     */
    private Map<String, Object> extractPdfInfo(java.io.InputStream pdfInputStream) {
        Map<String, Object> info = new HashMap<>();
        
        try (org.apache.pdfbox.pdmodel.PDDocument document = 
             org.apache.pdfbox.pdmodel.PDDocument.load(pdfInputStream)) {
            
            info.put("totalPages", document.getNumberOfPages());
            
            // Get dimensions of first page
            if (document.getNumberOfPages() > 0) {
                org.apache.pdfbox.pdmodel.PDPage firstPage = document.getPage(0);
                org.apache.pdfbox.pdmodel.common.PDRectangle pageSize = firstPage.getMediaBox();
                info.put("pageWidth", (int) pageSize.getWidth());
                info.put("pageHeight", (int) pageSize.getHeight());
            }
            
            return info;
            
        } catch (Exception e) {
            logger.error("Error extracting PDF info: ", e);
            // Return default values
            info.put("totalPages", 1);
            info.put("pageWidth", 612); // Default US Letter width
            info.put("pageHeight", 792); // Default US Letter height
            return info;
        }
    }
    
    /**
     * Get PDF page as image
     */
    @GetMapping("/media/{mediaId}/pdf/page/{pageNumber}/image")
    public ResponseEntity<byte[]> getPdfPageAsImage(
            @PathVariable String mediaId,
            @PathVariable int pageNumber,
            @RequestParam(defaultValue = "1200") int width,
            @RequestParam(defaultValue = "1600") int height,
            @RequestParam(defaultValue = "150") int dpi,
            HttpServletRequest request) {
        
        logger.info("Getting PDF page {} as image for media: {}", pageNumber, mediaId);
        
        try {
            // Get media details
            NodeGalleryDTO media = galleryService.getMediaById(mediaId);
            
            // Verify it's a PDF
            if (!isPdfFile(media)) {
                return ResponseEntity.badRequest().build();
            }
            
            // Check permissions
            boolean isPublic = media.getIsPublic() == null || media.getIsPublic();
            if (!isPublic && !isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            // Get PDF and convert page to image
            MediaDownloadDTO downloadData = galleryService.downloadMedia(mediaId);
            byte[] imageBytes = convertPdfPageToImage(downloadData.getResource().getInputStream(), 
                                                     pageNumber, width, height, dpi);
            
            if (imageBytes == null) {
                return ResponseEntity.notFound().build();
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentLength(imageBytes.length);
            headers.setCacheControl("public, max-age=3600"); // 1 hour cache
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(imageBytes);
                
        } catch (Exception e) {
            logger.error("Error getting PDF page as image: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get temporary PDF page as image (for PDFs being annotated before upload)
     */
    @GetMapping("/temp/{tempFileName}/page/{pageNumber}/image")
    public ResponseEntity<byte[]> getTempPdfPageAsImage(
            @PathVariable String tempFileName,
            @PathVariable int pageNumber,
            @RequestParam(defaultValue = "1200") int width,
            @RequestParam(defaultValue = "1600") int height,
            @RequestParam(defaultValue = "150") int dpi,
            HttpServletRequest request) {
        
        logger.info("Getting temporary PDF page {} as image for file: {}", pageNumber, tempFileName);
        
        try {
            // Get temp PDF file
            byte[] imageBytes = galleryService.convertTempPdfPageToImage(
                tempFileName, pageNumber, width, height, dpi);
            
            if (imageBytes == null) {
                return ResponseEntity.notFound().build();
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentLength(imageBytes.length);
            headers.setCacheControl("no-cache, no-store, must-revalidate"); // Don't cache temp files
            headers.setPragma("no-cache");
            headers.setExpires(0);
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(imageBytes);
                
        } catch (Exception e) {
            logger.error("Error getting temporary PDF page as image: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Convert PDF page to image using PDFBox
     */
    private byte[] convertPdfPageToImage(java.io.InputStream pdfInputStream, 
                                       int pageNumber, int width, int height, int dpi) {
        try (org.apache.pdfbox.pdmodel.PDDocument document = 
             org.apache.pdfbox.pdmodel.PDDocument.load(pdfInputStream)) {
            
            // Validate page number (1-based)
            if (pageNumber < 1 || pageNumber > document.getNumberOfPages()) {
                return null;
            }
            
            // Convert to 0-based index
            int pageIndex = pageNumber - 1;
            
            // Create PDFRenderer
            org.apache.pdfbox.rendering.PDFRenderer pdfRenderer = 
                new org.apache.pdfbox.rendering.PDFRenderer(document);
            
            // Calculate scale factor from DPI
            @SuppressWarnings("unused")
			float scale = dpi / 72f; // PDF default is 72 DPI
            
            // Render page to BufferedImage
            java.awt.image.BufferedImage bufferedImage = 
                pdfRenderer.renderImageWithDPI(pageIndex, dpi, org.apache.pdfbox.rendering.ImageType.RGB);
            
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
            return baos.toByteArray();
            
        } catch (Exception e) {
            logger.error("Error converting PDF page to image: ", e);
            return null;
        }
    }
    
    /**
     * Upload single media file
     */
    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeGalleryDTO>> uploadMedia(
            @RequestParam("file") MultipartFile file,
            @Valid @ModelAttribute UploadMediaRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Uploading media file {} for node: {}", 
                   file.getOriginalFilename(), request.getNodeId());
        
        try {
            NodeGalleryDTO uploadedMedia = galleryService.uploadMedia(file, request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Media uploaded successfully", uploadedMedia)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ValidationException e) {
            logger.error("Validation error during upload: {}", e.getMessage());
            throw e;
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Business rule violation: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error uploading media: ", e);
            throw new ServerErrorException("Failed to upload media");
        }
    }
    
    /**
     * Upload multiple media files
     */
    @PostMapping("/upload/multiple")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeGalleryDTO>>> uploadMultipleMedia(
            @RequestParam("files") MultipartFile[] files,
            @Valid @ModelAttribute UploadMediaRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Uploading {} media files for node: {}", 
                   files.length, request.getNodeId());
        
        try {
            List<NodeGalleryDTO> uploadedMedia = galleryService.uploadMultipleMedia(files, request);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Media files uploaded successfully", uploadedMedia)
                    .withPath(httpRequest.getRequestURI())
            );
            
        } catch (ValidationException e) {
            logger.error("Validation error during bulk upload: {}", e.getMessage());
            throw e;
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error uploading multiple media: ", e);
            throw new ServerErrorException("Failed to upload media files");
        }
    }
    
    @GetMapping("/media/{mediaId}/pdf")
    public ResponseEntity<byte[]> servePdf(
        @PathVariable String mediaId,
        HttpServletRequest request,
        HttpServletResponse response) {
        
        logger.info("Serving PDF file: {}", mediaId);
        
        try {
            // Get media details
            NodeGalleryDTO media = galleryService.getMediaById(mediaId);
            
            // Verify it's a PDF
            if (!isPdfFile(media)) {
                return ResponseEntity.badRequest().build();
            }
            
            // Check permissions (same as your existing logic)
            boolean isPublic = media.getIsPublic() == null || media.getIsPublic();
            if (!isPublic && !isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            // Get file content as byte array
            MediaDownloadDTO downloadData = galleryService.downloadMedia(mediaId);
            byte[] pdfBytes = downloadData.getResource().getInputStream().readAllBytes();
            
            // Set proper headers for PDF.js
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentLength(pdfBytes.length);
            headers.setCacheControl("public, max-age=3600"); // 1 hour cache
            headers.set("Accept-Ranges", "bytes"); // Enable byte-range requests
            headers.set("Content-Disposition", "inline; filename=\"" + downloadData.getFileName() + "\"");
            
            // Handle byte-range requests (important for large PDFs)
            String rangeHeader = request.getHeader("Range");
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                return handleRangeRequest(pdfBytes, rangeHeader, headers);
            }
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
                
        } catch (Exception e) {
            logger.error("Error serving PDF: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private boolean isPdfFile(NodeGalleryDTO media) {
        return "application/pdf".equals(media.getMimeType()) ||
               (media.getOriginalFileName() != null && 
                media.getOriginalFileName().toLowerCase().endsWith(".pdf"));
    }

    private boolean isAuthenticated() {
        return SecurityContextHolder.getContext().getAuthentication() != null &&
               SecurityContextHolder.getContext().getAuthentication().isAuthenticated();
    }

    private ResponseEntity<byte[]> handleRangeRequest(byte[] pdfBytes, String rangeHeader, HttpHeaders headers) {
        try {
            // Parse range header: bytes=start-end
            String range = rangeHeader.substring(6); // Remove "bytes="
            String[] ranges = range.split("-");
            
            int start = Integer.parseInt(ranges[0]);
            int end = ranges.length > 1 && !ranges[1].isEmpty() 
                ? Integer.parseInt(ranges[1]) 
                : pdfBytes.length - 1;
                
            // Validate range
            if (start > end || start >= pdfBytes.length) {
                return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE).build();
            }
            
            end = Math.min(end, pdfBytes.length - 1);
            int contentLength = end - start + 1;
            
            // Extract requested bytes
            byte[] rangeBytes = new byte[contentLength];
            System.arraycopy(pdfBytes, start, rangeBytes, 0, contentLength);
            
            // Set partial content headers
            headers.setContentLength(contentLength);
            headers.set("Content-Range", String.format("bytes %d-%d/%d", start, end, pdfBytes.length));
            
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .headers(headers)
                .body(rangeBytes);
                
        } catch (Exception e) {
            // Fall back to full content
            return ResponseEntity.ok().headers(headers).body(pdfBytes);
        }
    }
    
    /**
     * Serve media file for display/streaming
     * Public files (isPublic = true or null) don't require authentication
     * Private files (isPublic = false) require authentication
     */
    @GetMapping("/media/{mediaId}")
    public ResponseEntity<Resource> serveMedia(
            @PathVariable String mediaId,
            HttpServletResponse response,
            HttpServletRequest request) {
        
        logger.info("Serving media file: {}", mediaId);
        
        try {
            // Get media details first to check public status
            NodeGalleryDTO media = galleryService.getMediaById(mediaId);
            
            // Check if authentication is required
            boolean isPublic = media.getIsPublic() == null || media.getIsPublic();
            
            if (!isPublic) {
                // Private file - require authentication
                if (SecurityContextHolder.getContext().getAuthentication() == null || 
                    !SecurityContextHolder.getContext().getAuthentication().isAuthenticated()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                }
            }
            
            // Get the file download data
            MediaDownloadDTO downloadData = galleryService.downloadMedia(mediaId);
            
            // List<String> allowedOriginsList = Arrays.asList(allowedOrigins.split(","));
            
            // Determine which origin to return
            // String origin = request.getHeader("Origin");
            // String allowOrigin = "*"; // default
            
            // if (origin != null && allowedOriginsList.contains(origin)) {
            //     allowOrigin = origin;
            // }
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + downloadData.getFileName() + "\"")
                    // .header("Access-Control-Allow-Origin", allowOrigin)
                    .contentType(MediaType.parseMediaType(downloadData.getContentType()))
                    .contentLength(downloadData.getFileSize())
                    .body(downloadData.getResource());
                    
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found for serving: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error serving media: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get media details by ID
     */
    @GetMapping("/{mediaId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeGalleryDTO>> getMediaById(
            @PathVariable String mediaId,
            HttpServletRequest request) {
        
        logger.info("Fetching media details for ID: {}", mediaId);
        
        try {
            NodeGalleryDTO media = galleryService.getMediaById(mediaId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media details retrieved successfully", media)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching media details: ", e);
            throw new ServerErrorException("Failed to fetch media details");
        }
    }
    
    /**
     * Update media details
     */
    @PutMapping("/{mediaId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeGalleryDTO>> updateMediaDetails(
            @PathVariable String mediaId,
            @Valid @RequestBody NodeGalleryDTO galleryDTO,
            HttpServletRequest request) {
        
        logger.info("Updating media details for ID: {}", mediaId);
        
        try {
            NodeGalleryDTO updatedMedia = galleryService.updateMediaDetails(mediaId, galleryDTO);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media updated successfully", updatedMedia)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot update media: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating media: ", e);
            throw new ServerErrorException("Failed to update media");
        }
    }
    
    /**
     * Delete media
     */
    @DeleteMapping("/{mediaId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteMedia(
            @PathVariable String mediaId,
            HttpServletRequest request) {
        
        logger.info("Deleting media with ID: {}", mediaId);
        
        try {
            String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
            
            // Check if user can delete this media
            if (!galleryService.canUserDeleteMedia(mediaId, currentUserId)) {
                throw new BusinessException("You don't have permission to delete this media");
            }
            
            galleryService.deleteMedia(mediaId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media deleted successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete media: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting media: ", e);
            throw new ServerErrorException("Failed to delete media");
        }
    }
    
    /**
     * Download media file
     */
    @GetMapping("/{mediaId}/download")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Resource> downloadMedia(
            @PathVariable String mediaId,
            HttpServletResponse response) {
        
        logger.info("Downloading media file: {}", mediaId);
        
        try {
            MediaDownloadDTO downloadData = galleryService.downloadMedia(mediaId);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                           "attachment; filename=\"" + downloadData.getFileName() + "\"")
                    .contentType(MediaType.parseMediaType(downloadData.getContentType()))
                    .contentLength(downloadData.getFileSize())
                    .body(downloadData.getResource());
                    
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found for download: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error downloading media: ", e);
            throw new ServerErrorException("Failed to download media");
        }
    }
    
    /**
     * Stream media file (for videos)
     */
    @GetMapping("/{mediaId}/stream")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Resource> streamMedia(
            @PathVariable String mediaId,
            @RequestHeader(value = "Range", required = false) String range,
            HttpServletResponse response) {
        
        logger.info("Streaming media file: {} with range: {}", mediaId, range);
        
        try {
            MediaStreamDTO streamData = galleryService.streamMedia(mediaId, range);
            
            if (range != null) {
                return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                        .contentType(MediaType.parseMediaType(streamData.getContentType()))
                        .header(HttpHeaders.CONTENT_RANGE, streamData.getContentRange())
                        .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                        .contentLength(streamData.getContentLength())
                        .body(streamData.getResource());
            } else {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(streamData.getContentType()))
                        .contentLength(streamData.getFileSize())
                        .body(streamData.getResource());
            }
                    
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found for streaming: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error streaming media: ", e);
            throw new ServerErrorException("Failed to stream media");
        }
    }
    
    /**
     * Get node gallery with pagination
     */
    @GetMapping("/node/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getNodeGallery(
            @PathVariable String nodeId,
            @PageableDefault(size = 20, sort = "sortOrder", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching gallery for node: {}", nodeId);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getNodeGallery(nodeId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Node gallery retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching node gallery: ", e);
            throw new ServerErrorException("Failed to fetch node gallery");
        }
    }
    
    /**
     * Get node gallery by media type
     */
    @GetMapping("/node/{nodeId}/type/{mediaType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getNodeGalleryByType(
            @PathVariable String nodeId,
            @PathVariable String mediaType,
            @PageableDefault(size = 20, sort = "sortOrder", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching {} media for node: {}", mediaType, nodeId);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getNodeGalleryByType(nodeId, mediaType, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media by type retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching media by type: ", e);
            throw new ServerErrorException("Failed to fetch media by type");
        }
    }
    
    /**
     * Get node gallery by category
     */
    @GetMapping("/node/{nodeId}/category/{category}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getNodeGalleryByCategory(
            @PathVariable String nodeId,
            @PathVariable String category,
            @PageableDefault(size = 20, sort = "sortOrder", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching {} category media for node: {}", category, nodeId);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getNodeGalleryByCategory(nodeId, category, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media by category retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching media by category: ", e);
            throw new ServerErrorException("Failed to fetch media by category");
        }
    }
    
    /**
     * Get public media for a node
     */
    @GetMapping("/node/{nodeId}/public")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getPublicGallery(
            @PathVariable String nodeId,
            @PageableDefault(size = 20, sort = "sortOrder", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching public media for node: {}", nodeId);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getPublicGallery(nodeId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Public media retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching public media: ", e);
            throw new ServerErrorException("Failed to fetch public media");
        }
    }
    
    /**
     * Get user uploads
     */
    @GetMapping("/user/{userId}/uploads")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.name")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getUserUploads(
            @PathVariable String userId,
            @PageableDefault(size = 20, sort = "uploadedDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching uploads for user: {}", userId);
        
        try {
            Page<NodeGalleryDTO> uploads = galleryService.getUserUploads(userId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("User uploads retrieved successfully", uploads)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching user uploads: ", e);
            throw new ServerErrorException("Failed to fetch user uploads");
        }
    }
    
    /**
     * Search gallery by caption
     */
    @GetMapping("/node/{nodeId}/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> searchGalleryByCaption(
            @PathVariable String nodeId,
            @RequestParam String searchTerm,
            @PageableDefault(size = 20, sort = "uploadedDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching gallery for node: {} with term: {}", nodeId, searchTerm);
        
        try {
            Page<NodeGalleryDTO> results = galleryService.searchGalleryByCaption(nodeId, searchTerm, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", results)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error searching gallery: ", e);
            throw new ServerErrorException("Failed to search gallery");
        }
    }
    
    /**
     * Get gallery summary for a node
     */
    @GetMapping("/node/{nodeId}/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<GallerySummaryDTO>> getGallerySummary(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching gallery summary for node: {}", nodeId);
        
        try {
            GallerySummaryDTO summary = galleryService.getGallerySummary(nodeId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Gallery summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching gallery summary: ", e);
            throw new ServerErrorException("Failed to fetch gallery summary");
        }
    }
    
    /**
     * Get recent uploads for multiple nodes
     */
    @GetMapping("/recent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeGalleryDTO>>> getRecentUploads(
            @RequestParam List<String> nodeIds,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching recent uploads for {} nodes, limit: {}", nodeIds.size(), limit);
        
        try {
            List<NodeGalleryDTO> recentUploads = galleryService.getRecentUploads(nodeIds, limit);
            
            return ResponseEntity.ok(
                responseBuilder.success("Recent uploads retrieved successfully", recentUploads)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching recent uploads: ", e);
            throw new ServerErrorException("Failed to fetch recent uploads");
        }
    }
    
    /**
     * Update media order for a node
     */
    @PutMapping("/node/{nodeId}/reorder")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> updateMediaOrder(
            @PathVariable String nodeId,
            @RequestBody List<String> mediaIds,
            HttpServletRequest request) {
        
        logger.info("Reordering media for node: {}", nodeId);
        
        try {
            galleryService.updateMediaOrder(nodeId, mediaIds);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media order updated successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error updating media order: ", e);
            throw new ServerErrorException("Failed to update media order");
        }
    }
    
    /**
     * Move media to different category
     */
    @PutMapping("/{mediaId}/category")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> moveMediaToCategory(
            @PathVariable String mediaId,
            @RequestParam String newCategory,
            HttpServletRequest request) {
        
        logger.info("Moving media {} to category: {}", mediaId, newCategory);
        
        try {
            galleryService.moveMediaToCategory(mediaId, newCategory);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media moved to new category successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error moving media to category: ", e);
            throw new ServerErrorException("Failed to move media to category");
        }
    }
    
    /**
     * Bulk update media category
     */
    @PutMapping("/bulk/category")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> bulkUpdateMediaCategory(
            @RequestParam List<String> mediaIds,
            @RequestParam String category,
            HttpServletRequest request) {
        
        logger.info("Bulk updating {} media items to category: {}", mediaIds.size(), category);
        
        try {
            galleryService.bulkUpdateMediaCategory(mediaIds, category);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media categories updated successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error bulk updating media categories: ", e);
            throw new ServerErrorException("Failed to bulk update media categories");
        }
    }
    
    /**
     * Bulk update media visibility
     */
    @PutMapping("/bulk/visibility")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> bulkUpdateMediaVisibility(
            @RequestParam List<String> mediaIds,
            @RequestParam boolean isPublic,
            HttpServletRequest request) {
        
        logger.info("Bulk updating visibility for {} media items to: {}", mediaIds.size(), isPublic);
        
        try {
            galleryService.bulkUpdateMediaVisibility(mediaIds, isPublic);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media visibility updated successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error bulk updating media visibility: ", e);
            throw new ServerErrorException("Failed to bulk update media visibility");
        }
    }
    
    /**
     * Get media statistics for a node
     */
    @GetMapping("/node/{nodeId}/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUploadStatistics(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "30") int days,
            HttpServletRequest request) {
        
        logger.info("Fetching upload statistics for node: {} for last {} days", nodeId, days);
        
        try {
            Map<String, Object> statistics = galleryService.getUploadStatistics(nodeId, days);
            
            return ResponseEntity.ok(
                responseBuilder.success("Upload statistics retrieved successfully", statistics)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error fetching upload statistics: ", e);
            throw new ServerErrorException("Failed to fetch upload statistics");
        }
    }
    
    /**
     * Get media metadata
     */
    @GetMapping("/{mediaId}/metadata")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMediaMetadata(
            @PathVariable String mediaId,
            HttpServletRequest request) {
        
        logger.info("Fetching metadata for media: {}", mediaId);
        
        try {
            Map<String, Object> metadata = galleryService.getMediaMetadata(mediaId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media metadata retrieved successfully", metadata)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching media metadata: ", e);
            throw new ServerErrorException("Failed to fetch media metadata");
        }
    }
    
    /**
     * Update media metadata
     */
    @PutMapping("/{mediaId}/metadata")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> updateMediaMetadata(
            @PathVariable String mediaId,
            @RequestBody Map<String, Object> metadata,
            HttpServletRequest request) {
        
        logger.info("Updating metadata for media: {}", mediaId);
        
        try {
            galleryService.updateMediaMetadata(mediaId, metadata);
            
            return ResponseEntity.ok(
                responseBuilder.success("Media metadata updated successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating media metadata: ", e);
            throw new ServerErrorException("Failed to update media metadata");
        }
    }
    
    /**
     * Export node gallery
     */
    @GetMapping("/node/{nodeId}/export")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<List<NodeGalleryDTO>>> exportNodeGallery(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Exporting gallery for node: {}", nodeId);
        
        try {
            List<NodeGalleryDTO> gallery = galleryService.exportNodeGallery(nodeId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Gallery exported successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error exporting gallery: ", e);
            throw new ServerErrorException("Failed to export gallery");
        }
    }
    
    /**
     * Delete all gallery items for a node
     */
    @DeleteMapping("/node/{nodeId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> deleteNodeGallery(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Deleting all gallery items for node: {}", nodeId);
        
        try {
            galleryService.deleteNodeGallery(nodeId);
            
            return ResponseEntity.ok(
                responseBuilder.success("Node gallery deleted successfully")
                    .withPath(request.getRequestURI())
            );
            
        } catch (Exception e) {
            logger.error("Error deleting node gallery: ", e);
            throw new ServerErrorException("Failed to delete node gallery");
        }
    }
    
    /**
     * Check if current user can delete media
     */
    @GetMapping("/{mediaId}/can-delete")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canDeleteMedia(
            @PathVariable String mediaId,
            HttpServletRequest request) {
        
        logger.info("Checking delete permission for media: {}", mediaId);
        
        try {
            String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
            boolean canDelete = galleryService.canUserDeleteMedia(mediaId, currentUserId);
            
            Map<String, Boolean> response = Map.of("canDelete", canDelete);
            
            return ResponseEntity.ok(
                responseBuilder.success("Delete permission check completed", response)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Media not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error checking delete permission: ", e);
            throw new ServerErrorException("Failed to check delete permission");
        }
    }
    
    /**
     * Get hierarchical gallery (node and descendants) with depth control
     */
    @GetMapping("/node/{nodeId}/hierarchical")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getHierarchicalGallery(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "-1") Integer depth,
            @RequestParam(required = false) String mediaType,
            @RequestParam(required = false) String mediaCategory,
            @PageableDefault(size = 20, sort = "updateDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching hierarchical gallery for node: {}, depth: {}, mediaType: {}, mediaCategory: {}", 
                   nodeId, depth, mediaType, mediaCategory);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getHierarchicalGallery(nodeId, depth, mediaType, mediaCategory, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Hierarchical gallery retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching hierarchical gallery: ", e);
            throw new ServerErrorException("Failed to fetch hierarchical gallery");
        }
    }
    
    /**
     * Get hierarchical gallery with date range filtering
     */
    @GetMapping("/node/{nodeId}/hierarchical/date-range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getHierarchicalGalleryWithDateRange(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "-1") Integer depth,
            @RequestParam(required = false) String mediaType,
            @RequestParam(required = false) String mediaCategory,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.sql.Timestamp startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.sql.Timestamp endDate,
            @PageableDefault(size = 20, sort = "updateDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching hierarchical gallery with date range for node: {}, depth: {}, from: {} to: {}", 
                   nodeId, depth, startDate, endDate);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getHierarchicalGalleryWithDateRange(
                nodeId, depth, mediaType, mediaCategory, startDate, endDate, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Hierarchical gallery with date range retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching hierarchical gallery with date range: ", e);
            throw new ServerErrorException("Failed to fetch hierarchical gallery with date range");
        }
    }
    
    /**
     * Get node hierarchy structure with media counts
     */
    @GetMapping("/node/{nodeId}/hierarchy")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeHierarchyDTO>>> getNodeHierarchyWithMediaCount(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "-1") Integer depth,
            @RequestParam(required = false) String mediaType,
            @RequestParam(required = false) String mediaCategory,
            HttpServletRequest request) {
        
        logger.info("Fetching node hierarchy with media count for node: {}, depth: {}", nodeId, depth);
        
        try {
            List<NodeHierarchyDTO> hierarchy = galleryService.getNodeHierarchyWithMediaCount(nodeId, depth, mediaType, mediaCategory);
            
            return ResponseEntity.ok(
                responseBuilder.success("Node hierarchy with media count retrieved successfully", hierarchy)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node hierarchy: ", e);
            throw new ServerErrorException("Failed to fetch node hierarchy");
        }
    }
    
    /**
     * Get hierarchical gallery summary with statistics
     */
    @GetMapping("/node/{nodeId}/hierarchical/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<HierarchicalGallerySummaryDTO>> getHierarchicalGallerySummary(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "-1") Integer depth,
            HttpServletRequest request) {
        
        logger.info("Fetching hierarchical gallery summary for node: {}, depth: {}", nodeId, depth);
        
        try {
            HierarchicalGallerySummaryDTO summary = galleryService.getHierarchicalGallerySummary(nodeId, depth);
            
            return ResponseEntity.ok(
                responseBuilder.success("Hierarchical gallery summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching hierarchical gallery summary: ", e);
            throw new ServerErrorException("Failed to fetch hierarchical gallery summary");
        }
    }
    
    /**
     * Convenience endpoint: Get node and immediate children gallery
     */
    @GetMapping("/node/{nodeId}/with-children")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getNodeAndChildrenGallery(
            @PathVariable String nodeId,
            @PageableDefault(size = 20, sort = "updateDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching gallery for node and its immediate children: {}", nodeId);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getNodeAndChildrenGallery(nodeId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Node and children gallery retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node and children gallery: ", e);
            throw new ServerErrorException("Failed to fetch node and children gallery");
        }
    }
    
    /**
     * Convenience endpoint: Get node and all descendants gallery
     */
    @GetMapping("/node/{nodeId}/with-all-descendants")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getNodeAndAllDescendantsGallery(
            @PathVariable String nodeId,
            @PageableDefault(size = 20, sort = "updateDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching gallery for node and all its descendants: {}", nodeId);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getNodeAndAllDescendantsGallery(nodeId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Node and all descendants gallery retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node and all descendants gallery: ", e);
            throw new ServerErrorException("Failed to fetch node and all descendants gallery");
        }
    }
    
    /**
     * Convenience endpoint: Get only node's own media (no descendants)
     */
    @GetMapping("/node/{nodeId}/only")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getNodeOnlyGallery(
            @PathVariable String nodeId,
            @PageableDefault(size = 20, sort = "updateDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching gallery for node only (no descendants): {}", nodeId);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getNodeOnlyGallery(nodeId, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Node only gallery retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching node only gallery: ", e);
            throw new ServerErrorException("Failed to fetch node only gallery");
        }
    }
    
    /**
     * Convenience endpoint: Get hierarchical images only
     */
    @GetMapping("/node/{nodeId}/hierarchical/images")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getHierarchicalImages(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "-1") Integer depth,
            @PageableDefault(size = 20, sort = "updateDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching hierarchical images for node: {}, depth: {}", nodeId, depth);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getHierarchicalImages(nodeId, depth, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Hierarchical images retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching hierarchical images: ", e);
            throw new ServerErrorException("Failed to fetch hierarchical images");
        }
    }
    
    /**
     * Convenience endpoint: Get hierarchical progress media
     */
    @GetMapping("/node/{nodeId}/hierarchical/progress")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getHierarchicalProgressMedia(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "-1") Integer depth,
            @PageableDefault(size = 20, sort = "updateDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching hierarchical progress media for node: {}, depth: {}", nodeId, depth);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getHierarchicalProgressMedia(nodeId, depth, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Hierarchical progress media retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching hierarchical progress media: ", e);
            throw new ServerErrorException("Failed to fetch hierarchical progress media");
        }
    }
    
    /**
     * Convenience endpoint: Get recent hierarchical uploads (last 30 days)
     */
    @GetMapping("/node/{nodeId}/hierarchical/recent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeGalleryDTO>>> getRecentHierarchicalUploads(
            @PathVariable String nodeId,
            @RequestParam(defaultValue = "-1") Integer depth,
            @PageableDefault(size = 20, sort = "updateDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching recent hierarchical uploads for node: {}, depth: {}", nodeId, depth);
        
        try {
            Page<NodeGalleryDTO> gallery = galleryService.getRecentHierarchicalUploads(nodeId, depth, pageable);
            
            return ResponseEntity.ok(
                responseBuilder.success("Recent hierarchical uploads retrieved successfully", gallery)
                    .withPath(request.getRequestURI())
            );
            
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching recent hierarchical uploads: ", e);
            throw new ServerErrorException("Failed to fetch recent hierarchical uploads");
        }
    }
}