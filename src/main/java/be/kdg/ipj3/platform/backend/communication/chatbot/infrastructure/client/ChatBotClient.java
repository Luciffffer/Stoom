package be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client;

import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.dtos.ChatBotRequestDto;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.dtos.FileUploadRequestDto;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.dtos.FileUploadResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "chatbot-client", url = "${chatbot.api-url}")
public interface ChatBotClient {
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    FileUploadResponseDto uploadFile(@RequestPart("file") MultipartFile file);

    @PostMapping(value="/chat")
    String sendMessageToChatBot(@RequestBody ChatBotRequestDto request);
    @DeleteMapping("/documents/{documentId}")
    void deleteDocument(@PathVariable("documentId") String documentId);

}
