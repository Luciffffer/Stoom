package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.aibot.AiBot;
import be.kdg.ipj3.tictactoe.backend.domain.aibot.AiBotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AiBotServiceTest {

    private AiBotService service;
    private AiBotRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(AiBotRepository.class);
        service = new AiBotService(repository);
    }

    @Test
    void getAllAiBotsReturnsAllBots() {
        var bots = List.of(
                new AiBot("easy", "Easy Bot", "aibots/easy.png", 1),
                new AiBot("medium", "Medium Bot", "aibots/medium.png", 2),
                new AiBot("hard", "Hard Bot", "aibots/hard.png", 3));
        when(repository.findAll()).thenReturn(bots);

        var result = service.getAllAiBots();

        assertThat(result).hasSize(3);
        assertThat(result).extracting(AiBot::getId).containsExactly("easy", "medium", "hard");
    }

    @Test
    void isSupportedReturnsTrueForExistingBot() {
        when(repository.findById("easy")).thenReturn(Optional.of(
                new AiBot("easy", "Easy Bot", "aibots/easy.png", 1)));

        assertThat(service.isSupported("easy")).isTrue();
    }

    @Test
    void isSupportedReturnsFalseForNonExistingBot() {
        when(repository.findById("superhard")).thenReturn(Optional.empty());

        assertThat(service.isSupported("superhard")).isFalse();
    }

    @Test
    void isSupportedReturnsFalseForNull() {
        assertThat(service.isSupported(null)).isFalse();
        verify(repository, never()).findById(any());
    }
}


