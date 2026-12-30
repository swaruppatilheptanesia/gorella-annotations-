package com.heptanesia.gorealla.service.impl.sales;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.heptanesia.gorealla.dto.sales.LeadMessagesDTO;
import com.heptanesia.gorealla.exception.ServerErrorException;
import com.heptanesia.gorealla.service.sales.GPTService;
import com.heptanesia.gorealla.service.sales.LeadMessagesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;
import com.heptanesia.gorealla.exception.ValidationException;

@Service
public class GPTServiceImpl implements GPTService {
    
    private static final Logger logger = LoggerFactory.getLogger(GPTServiceImpl.class);
    
    
    @Value("${openai.api.key}")
    private String apiKey;
    
    @Value("${openai.api.url:https://api.openai.com/v1/chat/completions}")
    private String apiUrl;
    
    @Value("${openai.model:gpt-4}")
    private String model;
    
    @Value("${openai.api.key:}")
    private String openAiApiKey;
    
    @Value("${openai.api.url:https://api.openai.com/v1/chat/completions}")
    private String openAiApiUrl;
    
    @Value("${openai.model:gpt-4}")
    private String defaultModel;
    
    @Value("${openai.max.tokens:1000}")
    private Integer maxTokens;
    
    @Value("${openai.temperature:0.7}")
    private Double temperature;
    
    @Value("${openai.conversation.history.limit:10}")
    private Integer conversationHistoryLimit;
    
    @Value("${openai.enabled:false}")
    private Boolean openAiEnabled;
    
    @Autowired
    private LeadMessagesService leadMessagesService;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // Track token usage per interaction (in-memory cache - consider Redis for production)
    private final Map<String, Integer> tokenUsageCache = new HashMap<>();
    
    @Override
    public String getChatResponse(String interactionId, String userMessage, boolean includeHistory) {
        logger.info("Getting chat response for interaction: {}", interactionId);
        
        if (!openAiEnabled) {
            logger.warn("OpenAI is disabled. Returning mock response.");
            return getMockResponse(userMessage);
        }
        
        if (openAiApiKey == null || openAiApiKey.isEmpty()) {
            logger.error("OpenAI API key not configured");
            throw new ServerErrorException("OpenAI API key not configured");
        }
        
        try {
            List<Map<String, String>> messages = new ArrayList<>();
            
            // Add system prompt
            messages.add(createMessage("system", getDefaultSystemPrompt()));
            
            // Add conversation history if requested
            if (includeHistory) {
                List<LeadMessagesDTO> history = getConversationHistory(interactionId);
                for (LeadMessagesDTO msg : history) {
                    String role = msg.getSenderType().equals("ChatBot") ? "assistant" : "user";
                    messages.add(createMessage(role, msg.getMessageContent()));
                }
            }
            
            // Add current user message
            messages.add(createMessage("user", userMessage));
            
            // Call OpenAI API
            String response = callOpenAI(messages, defaultModel, maxTokens, temperature);
            
            // Track token usage
            trackTokenUsage(interactionId, response);
            
            return response;
            
        } catch (Exception e) {
            logger.error("Error calling OpenAI API: ", e);
            throw new ServerErrorException("Failed to get AI response: " + e.getMessage());
        }
    }
    
    @Override
    public String getChatResponseWithSystemPrompt(String interactionId, String userMessage, 
                                                  String systemPrompt, boolean includeHistory) {
        logger.info("Getting chat response with custom system prompt for interaction: {}", interactionId);
        
        if (!openAiEnabled) {
            logger.warn("OpenAI is disabled. Returning mock response.");
            return getMockResponse(userMessage);
        }
        
        try {
            List<Map<String, String>> messages = new ArrayList<>();
            
            // Add custom system prompt
            messages.add(createMessage("system", systemPrompt));
            
            // Add conversation history if requested
            if (includeHistory) {
                List<LeadMessagesDTO> history = getConversationHistory(interactionId);
                for (LeadMessagesDTO msg : history) {
                    String role = msg.getSenderType().equals("ChatBot") ? "assistant" : "user";
                    messages.add(createMessage(role, msg.getMessageContent()));
                }
            }
            
            // Add current user message
            messages.add(createMessage("user", userMessage));
            
            // Call OpenAI API
            return callOpenAI(messages, defaultModel, maxTokens, temperature);
            
        } catch (Exception e) {
            logger.error("Error calling OpenAI API: ", e);
            throw new ServerErrorException("Failed to get AI response: " + e.getMessage());
        }
    }
    
    @Override
    public String getSimpleResponse(String userMessage) {
        logger.info("Getting simple response without context");
        
        if (!openAiEnabled) {
            return getMockResponse(userMessage);
        }
        
        try {
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(createMessage("system", getDefaultSystemPrompt()));
            messages.add(createMessage("user", userMessage));
            
            return callOpenAI(messages, defaultModel, maxTokens, temperature);
            
        } catch (Exception e) {
            logger.error("Error calling OpenAI API: ", e);
            throw new ServerErrorException("Failed to get AI response: " + e.getMessage());
        }
    }
    
    @Override
    public Double analyzeSentiment(String message) {
        logger.info("Analyzing sentiment for message");
        
        if (!openAiEnabled) {
            return 0.0; // Neutral sentiment
        }
        
        try {
            String prompt = "Analyze the sentiment of the following message and return ONLY a number between -1.0 (very negative) and 1.0 (very positive). Message: \"" + message + "\"";
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(createMessage("system", "You are a sentiment analysis expert. Return only a decimal number between -1.0 and 1.0."));
            messages.add(createMessage("user", prompt));
            
            String response = callOpenAI(messages, defaultModel, 50, 0.3);
            
            // Parse the response to get sentiment score
            return parseSentimentScore(response);
            
        } catch (Exception e) {
            logger.error("Error analyzing sentiment: ", e);
            return 0.0; // Return neutral on error
        }
    }
    
    @Override
    public String extractKeywords(String message) {
        logger.info("Extracting keywords from message");
        
        if (!openAiEnabled) {
            return "keyword1, keyword2, keyword3";
        }
        
        try {
            String prompt = "Extract the most important keywords from this message and return them as a comma-separated list. Message: \"" + message + "\"";
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(createMessage("system", "You are a keyword extraction expert. Return only comma-separated keywords."));
            messages.add(createMessage("user", prompt));
            
            return callOpenAI(messages, defaultModel, 100, 0.3);
            
        } catch (Exception e) {
            logger.error("Error extracting keywords: ", e);
            return "";
        }
    }
    
    @Override
    public String summarizeConversation(String interactionId) {
        logger.info("Summarizing conversation for interaction: {}", interactionId);
        
        if (!openAiEnabled) {
            return "This is a mock summary of the conversation.";
        }
        
        try {
            List<LeadMessagesDTO> history = getConversationHistory(interactionId);
            
            if (history.isEmpty()) {
                return "No conversation history available.";
            }
            
            // Build conversation text
            StringBuilder conversationText = new StringBuilder();
            for (LeadMessagesDTO msg : history) {
                String speaker = msg.getSenderType().equals("ChatBot") ? "AI" : "User";
                conversationText.append(speaker).append(": ").append(msg.getMessageContent()).append("\n");
            }
            
            String prompt = "Provide a concise summary of the following conversation:\n\n" + conversationText.toString();
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(createMessage("system", "You are an expert at summarizing conversations. Provide clear, concise summaries."));
            messages.add(createMessage("user", prompt));
            
            return callOpenAI(messages, defaultModel, 500, 0.5);
            
        } catch (Exception e) {
            logger.error("Error summarizing conversation: ", e);
            throw new ServerErrorException("Failed to summarize conversation: " + e.getMessage());
        }
    }
    
    @SuppressWarnings("deprecation")
	@Override
    public Map<String, Object> getUsageStatistics(String interactionId) {
        logger.info("Getting usage statistics for interaction: {}", interactionId);
        
        Map<String, Object> stats = new HashMap<>();
        
        Integer tokensUsed = tokenUsageCache.getOrDefault(interactionId, 0);
        
        // Estimate cost (approximate OpenAI pricing for GPT-4)
        // Input: $0.03 per 1K tokens, Output: $0.06 per 1K tokens
        // Average estimate: $0.045 per 1K tokens
        double estimatedCost = (tokensUsed / 1000.0) * 0.045;
        
        stats.put("tokensUsed", tokensUsed);
        stats.put("estimatedCost", BigDecimal.valueOf(estimatedCost).setScale(4, BigDecimal.ROUND_HALF_UP));
        stats.put("model", defaultModel);
        stats.put("interactionId", interactionId);
        
        return stats;
    }
    
    // ===== PRIVATE HELPER METHODS =====
    
    private String callOpenAI(List<Map<String, String>> messages, String model, 
                             Integer maxTokens, Double temperature) throws Exception {
        
        // Build request body
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);
        
        // Set headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openAiApiKey);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        // Make API call
        logger.debug("Calling OpenAI API with model: {}", model);
        ResponseEntity<String> response = restTemplate.exchange(
            openAiApiUrl,
            HttpMethod.POST,
            request,
            String.class
        );
        
        if (response.getStatusCode() != HttpStatus.OK) {
            logger.error("OpenAI API returned status: {}", response.getStatusCode());
            throw new ServerErrorException("OpenAI API call failed");
        }
        
        // Parse response
        JsonNode responseJson = objectMapper.readTree(response.getBody());
        String content = responseJson.path("choices").get(0).path("message").path("content").asText();
        
        // Log token usage
        int promptTokens = responseJson.path("usage").path("prompt_tokens").asInt(0);
        int completionTokens = responseJson.path("usage").path("completion_tokens").asInt(0);
        int totalTokens = responseJson.path("usage").path("total_tokens").asInt(0);
        
        logger.info("OpenAI API call successful. Tokens used - Prompt: {}, Completion: {}, Total: {}", 
                   promptTokens, completionTokens, totalTokens);
        
        return content.trim();
    }
    
    private List<LeadMessagesDTO> getConversationHistory(String interactionId) {
        try {
            // Get recent messages in chronological order
            Pageable pageable = PageRequest.of(0, conversationHistoryLimit, 
                                             Sort.by(Sort.Direction.DESC, "messageTimestamp"));
            
            List<LeadMessagesDTO> messages = leadMessagesService
                .getMessagesByInteraction(interactionId, pageable)
                .getContent();
            
            // Reverse to get chronological order (oldest first)
            Collections.reverse(messages);
            
            return messages;
            
        } catch (Exception e) {
            logger.warn("Error fetching conversation history: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    private Map<String, String> createMessage(String role, String content) {
        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }
    
    private String getDefaultSystemPrompt() {
        return "You are a helpful AI assistant for a sales and lead management system. " +
               "You help sales representatives interact with leads, answer questions about products, " +
               "and provide information in a professional and friendly manner. " +
               "Keep your responses concise, accurate, and relevant to sales and customer engagement.";
    }
    
    private String getMockResponse(String userMessage) {
        return "Thank you for your message: \"" + userMessage + "\". " +
               "This is a mock response because OpenAI integration is disabled. " +
               "To enable GPT responses, please configure your OpenAI API key in application.properties.";
    }
    
    private Double parseSentimentScore(String response) {
        try {
            // Extract number from response
            String cleaned = response.replaceAll("[^0-9.-]", "");
            double score = Double.parseDouble(cleaned);
            
            // Ensure it's within range
            if (score < -1.0) score = -1.0;
            if (score > 1.0) score = 1.0;
            
            return score;
            
        } catch (Exception e) {
            logger.warn("Could not parse sentiment score from: {}", response);
            return 0.0;
        }
    }
    
    private void trackTokenUsage(String interactionId, String response) {
        // This is a simple estimation based on response length
        // In production, use the actual token count from OpenAI API response
        int estimatedTokens = response.length() / 4; // Rough estimate: 1 token ≈ 4 characters
        
        tokenUsageCache.merge(interactionId, estimatedTokens, Integer::sum);
    }
    
    /**
     * Generate a concise summary from conversation text
     * Specifically designed for lead conversations
     */
    @Override
    public String generateLeadSummary(String conversationText) {
        logger.info("Generating lead summary from conversation");
        
        try {
            // Validate input
            if (conversationText == null || conversationText.trim().isEmpty()) {
                return "No conversation to summarize";
            }
            
            // Create system prompt for lead summary
            String systemPrompt = "Generate a concise professional summary (max 200 words) of this lead conversation.\n\n" +
                    "Include:\n" +
                    "- Key contact information mentioned\n" +
                    "- Main requirements or needs\n" +
                    "- Budget/timeline if discussed\n" +
                    "- Decision-making status\n" +
                    "- Next steps or follow-up needed\n" +
                    "- Important details or context\n\n" +
                    "Format as bullet points for easy scanning.";
            
            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("temperature", 0.3); // Lower temperature for more focused summaries
            requestBody.put("max_tokens", 300); // Limit response length
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));
            messages.add(Map.of("role", "user", "content", conversationText));
            requestBody.put("messages", messages);
            
            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            @SuppressWarnings("rawtypes")
            ResponseEntity<Map> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, Map.class);
            
            // Extract summary from response
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {            	
                @SuppressWarnings("unchecked")
				Map<String, Object> responseBody = response.getBody();
                @SuppressWarnings("unchecked")
				List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    @SuppressWarnings("unchecked")
                    Map<String, String> message = (Map<String, String>) firstChoice.get("message");
                    String summary = message.get("content");
                    
                    logger.info("Lead summary generated successfully, length: {}", summary.length());
                    
                    // Truncate to 500 characters if needed
                    if (summary.length() > 500) {
                        summary = summary.substring(0, 497) + "...";
                    }
                    
                    return summary;
                }
            }
            
            logger.warn("No summary generated from GPT response");
            return "Unable to generate summary at this time";
            
        } catch (Exception e) {
            logger.error("Error generating lead summary: ", e);
            throw new ServerErrorException("Failed to generate lead summary: " + e.getMessage());
        }
    }
    
    /**
     * Calculate lead temperature score based on conversation analysis
     */
    @Override
    public BigDecimal calculateLeadTemperature(String conversationText) {
        logger.info("Calculating lead temperature score");
        
        try {
            // Validate input
            if (conversationText == null || conversationText.trim().isEmpty()) {
                return BigDecimal.ZERO;
            }
            
            // Create system prompt for temperature calculation
            String systemPrompt = "Analyze this lead conversation and calculate a temperature score from 0-100.\n\n" +
                    "Scoring criteria:\n" +
                    "- Urgency (0-25 points): Immediate need vs future consideration\n" +
                    "- Budget (0-25 points): Budget confirmed vs unclear\n" +
                    "- Authority (0-25 points): Decision maker vs needs approval\n" +
                    "- Need (0-15 points): Clear need vs exploring options\n" +
                    "- Engagement (0-10 points): Highly responsive vs minimal engagement\n\n" +
                    "Return ONLY the numeric score (0-100), nothing else.";
            
            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("temperature", 0.1); // Very low temperature for consistent scoring
            requestBody.put("max_tokens", 10); // Only need a number
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));
            messages.add(Map.of("role", "user", "content", conversationText));
            requestBody.put("messages", messages);
            
            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            @SuppressWarnings("rawtypes")
            ResponseEntity<Map> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, Map.class);
            
            // Extract score from response
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            	@SuppressWarnings("unchecked")
                Map<String, Object> responseBody = response.getBody();
            	@SuppressWarnings("unchecked")
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    @SuppressWarnings("unchecked")
                    Map<String, String> message = (Map<String, String>) firstChoice.get("message");
                    String scoreText = message.get("content").trim();
                    
                    // Parse the score
                    try {
                        // Remove any non-numeric characters except decimal point
                        scoreText = scoreText.replaceAll("[^0-9.]", "");
                        BigDecimal score = new BigDecimal(scoreText);
                        
                        // Ensure score is between 0-100
                        if (score.compareTo(BigDecimal.ZERO) < 0) {
                            score = BigDecimal.ZERO;
                        } else if (score.compareTo(new BigDecimal("100")) > 0) {
                            score = new BigDecimal("100");
                        }
                        
                        logger.info("Lead temperature calculated: {}", score);
                        return score;
                        
                    } catch (NumberFormatException e) {
                        logger.error("Failed to parse temperature score: {}", scoreText);
                        return new BigDecimal("50"); // Default to warm
                    }
                }
            }
            
            logger.warn("No temperature score generated from GPT response");
            return new BigDecimal("50"); // Default to warm
            
        } catch (Exception e) {
            logger.error("Error calculating lead temperature: ", e);
            // Don't throw exception, return default score
            return new BigDecimal("50");
        }
    }
    
    /**
     * Get AI response specifically for lead conversations
     * Uses lead-specific system prompts and context
     */
    @SuppressWarnings("unchecked")
	@Override
    public String getLeadConversationResponse(String eventLeadId, String userMessage, boolean includeHistory) {
        logger.info("Getting lead conversation response for eventLeadId: {}, includeHistory: {}", 
                   eventLeadId, includeHistory);
        
        try {
            // Validate input
            if (userMessage == null || userMessage.trim().isEmpty()) {
                throw new ValidationException("User message cannot be empty");
            }
            
            // Create lead-specific system prompt
            String systemPrompt = "You are a professional sales assistant helping to capture and manage leads from events and interactions.\n\n" +
                    "Your responsibilities:\n" +
                    "1. Extract key information from user messages:\n" +
                    "   - Contact details (name, email, phone, company)\n" +
                    "   - Requirements and needs\n" +
                    "   - Budget information\n" +
                    "   - Timeline and urgency\n" +
                    "   - Decision-making authority\n" +
                    "   - Pain points and challenges\n\n" +
                    "2. Generate concise, actionable summaries\n\n" +
                    "3. Ask relevant follow-up questions to gather complete information\n\n" +
                    "4. Maintain a professional, helpful, and consultative tone\n\n" +
                    "5. Recognize buying signals and urgency indicators\n\n" +
                    "Format your responses to be:\n" +
                    "- Clear and concise\n" +
                    "- Professional yet conversational\n" +
                    "- Action-oriented\n" +
                    "- Focused on next steps";
            
            // Build messages list
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));
            
            // Include conversation history if requested
            if (includeHistory && eventLeadId != null) {
                try {
                    // Get recent messages from the interaction
                    // Note: You'll need to get the interactionId from eventLeadId first
                    // For now, we'll proceed without history if not available
                    logger.debug("Including conversation history for eventLeadId: {}", eventLeadId);
                    // TODO: Implement history retrieval when interaction service is available
                } catch (Exception e) {
                    logger.warn("Could not retrieve conversation history: {}", e.getMessage());
                }
            }
            
            // Add current user message
            messages.add(Map.of("role", "user", "content", userMessage));
            
            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("temperature", 0.7); // Balanced temperature for natural responses
            requestBody.put("max_tokens", 500); // Reasonable response length
            requestBody.put("messages", messages);
            
            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            @SuppressWarnings("rawtypes")
			ResponseEntity<Map> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, Map.class);
            
            // Extract AI response
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    Map<String, String> message = (Map<String, String>) firstChoice.get("message");
                    String aiResponse = message.get("content");
                    
                    logger.info("Lead conversation response generated successfully, length: {}", aiResponse.length());
                    return aiResponse;
                }
            }
            
            logger.warn("No response generated from GPT");
            return "I'm here to help! Could you please provide more details?";
            
        } catch (ValidationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error getting lead conversation response: ", e);
            throw new ServerErrorException("Failed to get AI response: " + e.getMessage());
        }
    }
}