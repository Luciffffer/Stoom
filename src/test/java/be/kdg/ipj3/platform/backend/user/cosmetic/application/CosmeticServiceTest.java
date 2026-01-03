package be.kdg.ipj3.platform.backend.user.cosmetic.application;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.internalapi.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.BDDMockito.given;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class CosmeticServiceTest {

    @Mock private CosmeticRepository cosmeticRepository;
    @Mock private UserCosmeticService userCosmeticService;

    @InjectMocks private CosmeticService sut;

    private Cosmetic cosmeticA;
    private Cosmetic cosmeticB;

    private final CosmeticId cosmeticAId = CosmeticId.create();
    private final CosmeticId cosmeticBId =  CosmeticId.create();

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

    @Nested
    class GetAllCosmeticsWithOwnershipTests {

        @Test
        void shouldReturnCosmeticsWithOwnershipAndActiveFlags() {
            // Arrange
            UserId userId = UserId.create();

            given(cosmeticA.getCosmeticId()).willReturn(cosmeticAId);
            given(cosmeticA.getCosmeticType()).willReturn(CosmeticType.AVATAR_FRAME);

            given(cosmeticB.getCosmeticId()).willReturn(cosmeticBId);
            given(cosmeticB.getCosmeticType()).willReturn(CosmeticType.GAME_FRAME);

            UserCosmetic userCosmeticA = mock(UserCosmetic.class);
            given(userCosmeticA.getCosmeticId()).willReturn(cosmeticAId);
            given(userCosmeticA.isActive()).willReturn(true);

            UserCosmetic userCosmeticB = mock(UserCosmetic.class);
            given(userCosmeticB.getCosmeticId()).willReturn(cosmeticBId);
            given(userCosmeticB.isActive()).willReturn(false);

            given(cosmeticRepository.findAll()).willReturn(List.of(cosmeticA, cosmeticB));
            given(userCosmeticService.getUserCosmetics(userId)).willReturn(List.of(userCosmeticA, userCosmeticB));

            // Act
            List<CosmeticDto> result = sut.getAllCosmeticsWithOwnership(userId, null);

            // Assert
            assertThat(result).hasSize(2);

            CosmeticDto dtoA = result.get(0);
            CosmeticDto dtoB = result.get(1);

            assertThat(dtoA.id()).isEqualTo(cosmeticAId.id());
            assertThat(dtoA.owned()).isTrue();
            assertThat(dtoA.active()).isTrue();

            assertThat(dtoB.id()).isEqualTo(cosmeticBId.id());
            assertThat(dtoB.owned()).isTrue();
            assertThat(dtoB.active()).isFalse();
        }

        @Test
        void shouldReturnEmptyListWhenNoCosmetics() {
            // Arrange
            UserId userId =  UserId.create();
            given(cosmeticRepository.findAll()).willReturn(List.of());

            // Act
            List<CosmeticDto> result = sut.getAllCosmeticsWithOwnership(userId, null);

            // Assert
            assertThat(result).isEmpty();
        }

        @Test
        void shouldFilterByTypeAndMapOwnership() {
            // Arrange
            UserId userId = UserId.create();
            CosmeticType type = CosmeticType.AVATAR_FRAME;

            given(cosmeticA.getCosmeticId()).willReturn(cosmeticAId);
            given(cosmeticA.getCosmeticType()).willReturn(CosmeticType.AVATAR_FRAME);

            UserCosmetic userCosmeticA = mock(UserCosmetic.class);
            given(userCosmeticA.getCosmeticId()).willReturn(cosmeticAId);
            given(userCosmeticA.isActive()).willReturn(true);

            given(cosmeticRepository.findAllByCosmeticType(type)).willReturn(List.of(cosmeticA));
            given(userCosmeticService.getUserCosmetics(userId)).willReturn(List.of(userCosmeticA));

            // Act
            List<CosmeticDto> result = sut.getAllCosmeticsWithOwnership(userId, type);

            // Assert
            assertThat(result).hasSize(1);
            CosmeticDto dto = result.get(0);
            assertThat(dto.id()).isEqualTo(cosmeticAId.id());
            assertThat(dto.owned()).isTrue();
            assertThat(dto.active()).isTrue();
        }
    }
}