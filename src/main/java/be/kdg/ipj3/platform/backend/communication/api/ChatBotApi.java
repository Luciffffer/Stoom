package be.kdg.ipj3.platform.backend.communication.api;

public interface ChatBotApi {
    String uploadGameRules(String gameRulesContent, String filename, String existingDocumentId);
}