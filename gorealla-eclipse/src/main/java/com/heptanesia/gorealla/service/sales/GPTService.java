package com.heptanesia.gorealla.service.sales;

import java.math.BigDecimal;
import java.util.Map;

public interface GPTService {
    
    /**
     * Send a chat message and get GPT response with conversation context
     * 
     * @param interactionId The interaction ID for context
     * @param userMessage The user's message
     * @param includeHistory Whether to include conversation history as context
     * @return GPT's response
     */
    String getChatResponse(String interactionId, String userMessage, boolean includeHistory);
    
    /**
     * Send a chat message with custom system prompt
     * 
     * @param interactionId The interaction ID for context
     * @param userMessage The user's message
     * @param systemPrompt Custom system instructions
     * @param includeHistory Whether to include conversation history
     * @return GPT's response
     */
    String getChatResponseWithSystemPrompt(String interactionId, String userMessage, 
                                          String systemPrompt, boolean includeHistory);
    
    /**
     * Get GPT response without conversation context (single message)
     * 
     * @param userMessage The user's message
     * @return GPT's response
     */
    String getSimpleResponse(String userMessage);
    
    /**
     * Analyze sentiment of a message
     * 
     * @param message The message to analyze
     * @return Sentiment score between -1.0 (negative) and 1.0 (positive)
     */
    Double analyzeSentiment(String message);
    
    /**
     * Extract keywords from a message
     * 
     * @param message The message to analyze
     * @return Comma-separated keywords
     */
    String extractKeywords(String message);
    
    /**
     * Summarize a conversation
     * 
     * @param interactionId The interaction ID
     * @return Summary of the conversation
     */
    String summarizeConversation(String interactionId);
    
    /**
     * Get GPT usage statistics for an interaction
     * 
     * @param interactionId The interaction ID
     * @return Map containing tokens used and estimated cost
     */
    Map<String, Object> getUsageStatistics(String interactionId);
    
    /**
     * Generate a concise summary from conversation text
     * Specifically designed for lead conversations
     * 
     * @param conversationText The full conversation text (user + AI messages)
     * @return Concise summary (max 500 characters) with key information:
     *         - Contact details mentioned
     *         - Requirements
     *         - Budget/timeline
     *         - Next steps
     */
    String generateLeadSummary(String conversationText);
    
    /**
     * Calculate lead temperature score based on conversation analysis
     * 
     * Scoring criteria:
     * - Urgency (0-25 points): Immediate need vs future consideration
     * - Budget (0-25 points): Budget confirmed vs unclear
     * - Authority (0-25 points): Decision maker vs needs approval
     * - Need (0-15 points): Clear need vs exploring options
     * - Engagement (0-10 points): Highly responsive vs minimal engagement
     * 
     * @param conversationText The full conversation text to analyze
     * @return Temperature score between 0-100:
     *         - 0-30: Cold
     *         - 31-60: Warm
     *         - 61-100: Hot
     */
    BigDecimal calculateLeadTemperature(String conversationText);
    
    /**
     * Get AI response specifically for lead conversations (not general chat)
     * Uses lead-specific system prompts and context
     * 
     * @param eventLeadId The EventLead ID for context
     * @param userMessage The user's message
     * @param includeHistory Whether to include conversation history
     * @return AI response optimized for lead capture:
     *         - Extracts key information
     *         - Asks relevant follow-up questions
     *         - Maintains professional tone
     *         - Focuses on next steps
     */
    String getLeadConversationResponse(String eventLeadId, String userMessage, boolean includeHistory);
}