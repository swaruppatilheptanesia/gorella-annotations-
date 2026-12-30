package com.heptanesia.gorealla.service.sales;

import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface WhisperService {
    
    /**
     * Transcribe audio file using Whisper service
     * 
     * @param audioFile The audio file to transcribe
     * @return Transcription result with text and metadata
     */
    Map<String, Object> transcribeAudio(MultipartFile audioFile);
    
    /**
     * Transcribe audio file with specific model
     * 
     * @param audioFile The audio file to transcribe
     * @param model Whisper model to use (tiny, base, small, medium, large)
     * @return Transcription result
     */
    Map<String, Object> transcribeAudio(MultipartFile audioFile, String model);
    
    /**
     * Transcribe audio file with language hint
     * 
     * @param audioFile The audio file to transcribe
     * @param model Whisper model to use
     * @param language Language code (e.g., 'en', 'es', 'fr')
     * @return Transcription result
     */
    Map<String, Object> transcribeAudio(MultipartFile audioFile, String model, String language);
    
    /**
     * Transcribe audio from file path stored in system
     * 
     * @param filePath Path to the audio file
     * @return Transcription result
     */
    Map<String, Object> transcribeFromPath(String filePath);
    
    /**
     * Check if Whisper service is available
     * 
     * @return true if service is healthy
     */
    boolean isServiceAvailable();
    
    /**
     * Get available Whisper models
     * 
     * @return Map of available models with details
     */
    Map<String, Object> getAvailableModels();
}