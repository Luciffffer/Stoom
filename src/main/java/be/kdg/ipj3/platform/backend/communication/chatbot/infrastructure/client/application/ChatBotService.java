package be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.application;


import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.ChatBotClient;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.dtos.FileUploadResponseDto;
import be.kdg.ipj3.platform.backend.game.internalapi.GameApi;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@Service
@Transactional
public class ChatBotService {

    private final ChatBotClient chatBotClient;
    private final GameApi gameApi;

    public ChatBotService(ChatBotClient chatBotClient, GameApi gameApi) {
        this.chatBotClient = chatBotClient;
        this.gameApi = gameApi;
    }

    /**
     * Converts a game rules string to a file and uploads it to the ChatBot API.
     *
     * @param gameRules the game rules content
     * @param filename  the filename to use for the upload
     * @return the response from the ChatBot API
     */
    public FileUploadResponseDto uploadGameRules(String gameRules, String filename, GameId gameId) {
        MultipartFile file = new MockMultipartFile(
                "file",
                filename,
                MediaType.TEXT_PLAIN_VALUE,
                gameRules.getBytes(StandardCharsets.UTF_8)
        );

        FileUploadResponseDto dto =  chatBotClient.uploadFile(file);
        gameApi.updateGameRulesDocumentId(gameId, dto.data().documentId());
        return dto;
    }

    /**
     * Deletes a document by ID from the ChatBot API.
     */
    public void deleteDocument(String documentId) {
        chatBotClient.deleteDocument(documentId);
    }



}

