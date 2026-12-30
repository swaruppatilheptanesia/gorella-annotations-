package com.heptanesia.gorealla.service.impl.sales;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.heptanesia.gorealla.exception.ServerErrorException;
import com.heptanesia.gorealla.service.sales.WhisperService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

@Service
public class WhisperServiceImpl implements WhisperService {
    
    private static final Logger logger = LoggerFactory.getLogger(WhisperServiceImpl.class);
    
    @Value("${whisper.service.url:http://localhost:5000}")
    private String whisperServiceUrl;
    
    @Value("${whisper.service.enabled:true}")
    private Boolean whisperServiceEnabled;
    
    @Value("${whisper.default.model:base}")
    private String defaultModel;
    
    @Value("${whisper.timeout.seconds:300}")
    private Integer timeoutSeconds;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    public Map<String, Object> transcribeAudio(MultipartFile audioFile) {
        return transcribeAudio(audioFile, defaultModel, null);
    }
    
    @Override
    public Map<String, Object> transcribeAudio(MultipartFile audioFile, String model) {
        return transcribeAudio(audioFile, model, null);
    }
    
    @Override
    public Map<String, Object> transcribeAudio(MultipartFile audioFile, String model, String language) {
        logger.info("Transcribing audio file: {} using model: {}", audioFile.getOriginalFilename(), model);
        
        if (!whisperServiceEnabled) {
            logger.warn("Whisper service is disabled");
            return getMockTranscription();
        }
        
        if (!isServiceAvailable()) {
            logger.error("Whisper service is not available");
            throw new ServerErrorException("Whisper transcription service is not available");
        }
        
        File tempFile = null;
        
        try {
            // Save multipart file to temp file
            tempFile = convertMultipartFileToFile(audioFile);
            
            // Prepare request
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new FileSystemResource(tempFile));
            body.add("model", model != null ? model : defaultModel);
            
            if (language != null && !language.isEmpty()) {
                body.add("language", language);
            }
            
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            
            // Call Whisper service
            String url = whisperServiceUrl + "/transcribe";
            logger.debug("Calling Whisper service at: {}", url);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                String.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode responseJson = objectMapper.readTree(response.getBody());
                
                if (responseJson.path("success").asBoolean()) {
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("transcription", responseJson.path("transcription").asText());
                    result.put("language", responseJson.path("language").asText());
                    result.put("durationSeconds", responseJson.path("duration_seconds").asDouble());
                    result.put("modelUsed", responseJson.path("model_used").asText());
                    result.put("timestamp", responseJson.path("timestamp").asText());
                    
                    logger.info("Transcription successful. Language: {}, Duration: {}s", 
                               result.get("language"), result.get("durationSeconds"));
                    
                    return result;
                } else {
                    String error = responseJson.path("error").asText("Unknown error");
                    logger.error("Whisper service returned error: {}", error);
                    throw new ServerErrorException("Transcription failed: " + error);
                }
            } else {
                logger.error("Whisper service returned status: {}", response.getStatusCode());
                throw new ServerErrorException("Transcription service error");
            }
            
        } catch (Exception e) {
            logger.error("Error transcribing audio: ", e);
            throw new ServerErrorException("Failed to transcribe audio: " + e.getMessage());
        } finally {
            // Clean up temp file
            if (tempFile != null && tempFile.exists()) {
                boolean deleted = tempFile.delete();
                if (deleted) {
                    logger.debug("Temporary file deleted: {}", tempFile.getAbsolutePath());
                }
            }
        }
    }
    
    @Override
    public Map<String, Object> transcribeFromPath(String filePath) {
        logger.info("Transcribing audio from path: {}", filePath);
        
        if (!whisperServiceEnabled) {
            return getMockTranscription();
        }
        
        try {
            File audioFile = new File(filePath);
            
            if (!audioFile.exists()) {
                throw new ServerErrorException("Audio file not found: " + filePath);
            }
            
            // Prepare request
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new FileSystemResource(audioFile));
            body.add("model", defaultModel);
            
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            
            // Call Whisper service
            String url = whisperServiceUrl + "/transcribe";
            
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                String.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode responseJson = objectMapper.readTree(response.getBody());
                
                Map<String, Object> result = new HashMap<>();
                result.put("success", responseJson.path("success").asBoolean());
                result.put("transcription", responseJson.path("transcription").asText());
                result.put("language", responseJson.path("language").asText());
                result.put("durationSeconds", responseJson.path("duration_seconds").asDouble());
                
                return result;
            } else {
                throw new ServerErrorException("Transcription service error");
            }
            
        } catch (Exception e) {
            logger.error("Error transcribing from path: ", e);
            throw new ServerErrorException("Failed to transcribe audio: " + e.getMessage());
        }
    }
    
    @Override
    public boolean isServiceAvailable() {
        try {
            String healthUrl = whisperServiceUrl + "/health";
            ResponseEntity<String> response = restTemplate.getForEntity(healthUrl, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode healthJson = objectMapper.readTree(response.getBody());
                return "healthy".equals(healthJson.path("status").asText());
            }
            
            return false;
            
        } catch (Exception e) {
            logger.warn("Whisper service health check failed: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public Map<String, Object> getAvailableModels() {
        try {
            String modelsUrl = whisperServiceUrl + "/models";
            ResponseEntity<String> response = restTemplate.getForEntity(modelsUrl, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode modelsJson = objectMapper.readTree(response.getBody());
                
                Map<String, Object> result = new HashMap<>();
                result.put("availableModels", modelsJson.path("available_models"));
                result.put("currentModel", modelsJson.path("current_model").asText());
                result.put("defaultModel", modelsJson.path("default_model").asText());
                
                return result;
            }
            
            return new HashMap<>();
            
        } catch (Exception e) {
            logger.error("Error getting available models: ", e);
            return new HashMap<>();
        }
    }
    
    // ===== PRIVATE HELPER METHODS =====
    
    private File convertMultipartFileToFile(MultipartFile multipartFile) throws IOException {
        String originalFilename = multipartFile.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
            : ".tmp";
        
        Path tempFile = Files.createTempFile("whisper_upload_", extension);
        Files.copy(multipartFile.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
        
        File file = tempFile.toFile();
        file.deleteOnExit(); // Ensure cleanup
        
        logger.debug("Converted multipart file to: {}", file.getAbsolutePath());
        
        return file;
    }
    
    private Map<String, Object> getMockTranscription() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("transcription", "This is a mock transcription because Whisper service is disabled.");
        result.put("language", "en");
        result.put("durationSeconds", 0.0);
        result.put("modelUsed", "mock");
        
        logger.warn("Returning mock transcription");
        
        return result;
    }
}