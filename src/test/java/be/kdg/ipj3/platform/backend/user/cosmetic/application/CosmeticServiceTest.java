package be.kdg.ipj3.platform.backend.user.cosmetic.application;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.CosmeticType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class CosmeticServiceTest {

    @Mock private CosmeticRepository cosmeticRepository;

    @InjectMocks private CosmeticService sut;

    private Cosmetic cosmeticA;
    private Cosmetic cosmeticB;

    @BeforeEach
    void setUp() {
        cosmeticA = mock(Cosmetic.class);
        cosmeticB = mock(Cosmetic.class);
    }

    @Nested
    class GetAllCosmeticsTests {

        @Test
        void shouldReturnAllCosmetics() {
            // Arrange
            given(cosmeticRepository.findAll()).willReturn(List.of(cosmeticA, cosmeticB));

            // Act
            List<Cosmetic> result = sut.getAllCosmetics();

            // Assert
            assertThat(result).hasSize(2);
            assertThat(result).containsExactly(cosmeticA, cosmeticB);
        }

        @Test
        void shouldReturnEmptyListWhenNoCosmetics() {
            // Arrange
            given(cosmeticRepository.findAll()).willReturn(List.of());

            // Act
            List<Cosmetic> result = sut.getAllCosmetics();

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class GetCosmeticsByTypeTests {

        @Test
        void shouldReturnCosmeticsOfGivenType() {
            // Arrange
            CosmeticType type = CosmeticType.AVATAR_FRAME;
            given(cosmeticRepository.findAllByCosmeticType(type)).willReturn(List.of(cosmeticA));

            // Act
            List<Cosmetic> result = sut.getCosmeticsByType(type);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result).contains(cosmeticA);
        }

        @Test
        void shouldReturnEmptyListWhenNoCosmeticsOfType() {
            // Arrange
            CosmeticType type = CosmeticType.GAME_FRAME;
            given(cosmeticRepository.findAllByCosmeticType(type)).willReturn(List.of());

            // Act
            List<Cosmetic> result = sut.getCosmeticsByType(type);

            // Assert
            assertThat(result).isEmpty();
        }
    }
}
