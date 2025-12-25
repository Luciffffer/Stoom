package be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.application;

import be.kdg.ipj3.platform.backend.communication.chatbot.application.ChatBotService;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.ChatBotClient;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.dtos.FileUploadResponseDto;
import be.kdg.ipj3.platform.backend.game.internalapi.GameApi;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatBotServiceTest {

    @Mock private ChatBotClient chatBotClient;
    @Mock private GameApi gameApi;
    @InjectMocks private ChatBotService sut;

    private GameId gameId;

    @BeforeEach
    void setUp() {
        gameId = new GameId("game-123");
    }

    @Nested
    class UploadGameRulesTests {

        @Test
        void shouldUploadGameRulesAndUpdateGameApi() throws IOException {
            // Arrange
            String rules = "These are the game rules";
            String filename = "rules.txt";
            FileUploadResponseDto responseDto = new FileUploadResponseDto(true,"200", "success", new FileUploadResponseDto.DataDto("test", "doc-123",1));
            given(chatBotClient.uploadFile(any())).willReturn(responseDto);

            // Act
            FileUploadResponseDto result = sut.uploadGameRules(rules, filename, gameId);

            // Assert
            assertThat(result).isEqualTo(responseDto);

            // Capture the file sent to the client
            ArgumentCaptor<MockMultipartFile> fileCaptor = ArgumentCaptor.forClass(MockMultipartFile.class);
            verify(chatBotClient).uploadFile(fileCaptor.capture());
            MockMultipartFile uploadedFile = fileCaptor.getValue();
            assertThat(uploadedFile.getOriginalFilename()).isEqualTo(filename);
            assertThat(new String(uploadedFile.getBytes())).isEqualTo(rules);

            // Verify game API is updated
            verify(gameApi).updateGameRulesDocumentId(gameId, "doc-123");
        }
    }

    @Nested
    class DeleteDocumentTests {

        @Test
        void shouldCallChatBotClientToDeleteDocument() {
            // Arrange
            String documentId = "doc-123";

            // Act
            sut.deleteDocument(documentId);

            // Assert
            verify(chatBotClient).deleteDocument(documentId);
        }
    }
}