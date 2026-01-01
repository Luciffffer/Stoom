package be.kdg.ipj3.platform.backend.user.cosmetic.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmeticRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserCosmeticServiceTest {

    @Mock private UserCosmeticRepository userCosmeticRepository;
    @Mock private CosmeticRepository cosmeticRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private UserCosmeticService sut;

    private UserId userId;
    private CosmeticId cosmeticId;
    private UserCosmetic userCosmeticA;
    private UserCosmetic userCosmeticB;
    private Cosmetic cosmetic;
    private User user;

    @BeforeEach
    void setUp() {
        userId = mock(UserId.class);
        cosmeticId = mock(CosmeticId.class);
        userCosmeticA = mock(UserCosmetic.class);
        userCosmeticB = mock(UserCosmetic.class);
        cosmetic = mock(Cosmetic.class);
        user = mock(User.class);
    }

    @Nested
    class GetUserCosmeticsTests {

        @Test
        void shouldReturnAllUserCosmetics() {
            // Arrange
            given(userCosmeticRepository.findAllByUser(userId)).willReturn(List.of(userCosmeticA, userCosmeticB));

            // Act
            List<UserCosmetic> result = sut.getUserCosmetics(userId);

            // Assert
            assertThat(result).hasSize(2);
            assertThat(result).containsExactly(userCosmeticA, userCosmeticB);
        }

        @Test
        void shouldReturnEmptyListWhenUserHasNoCosmetics() {
            // Arrange
            given(userCosmeticRepository.findAllByUser(userId)).willReturn(List.of());

            // Act
            List<UserCosmetic> result = sut.getUserCosmetics(userId);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class GetUserCosmeticsByTypeTests {

        @Test
        void shouldReturnUserCosmeticsOfGivenType() {
            // Arrange
            CosmeticType type = CosmeticType.AVATAR_FRAME;
            given(userCosmeticRepository.findAllByUserAndType(userId, type)).willReturn(List.of(userCosmeticA));

            // Act
            List<UserCosmetic> result = sut.getUserCosmeticsByType(userId, type);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result).contains(userCosmeticA);
        }

        @Test
        void shouldReturnEmptyListWhenUserHasNoCosmeticsOfType() {
            // Arrange
            CosmeticType type = CosmeticType.GAME_FRAME;
            given(userCosmeticRepository.findAllByUserAndType(userId, type)).willReturn(List.of());

            // Act
            List<UserCosmetic> result = sut.getUserCosmeticsByType(userId, type);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class GetUserCosmeticByCosmeticIdTests {

        @Test
        void shouldReturnUserCosmeticWithGivenCosmeticId() {
            // Arrange
            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId)).willReturn(List.of(userCosmeticA));

            // Act
            List<UserCosmetic> result = sut.getUserCosmeticByCosmeticId(userId, cosmeticId);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result).contains(userCosmeticA);
        }

        @Test
        void shouldReturnEmptyListWhenUserDoesNotHaveCosmeticWithGivenId() {
            // Arrange
            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId)).willReturn(List.of());

            // Act
            List<UserCosmetic> result = sut.getUserCosmeticByCosmeticId(userId, cosmeticId);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class PurchaseCosmeticTests {

        @Test
        void shouldPurchaseCosmeticSuccessfully() {
            // Arrange
            int tokenPrice = 100;
            int userBalance = 500;

            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId)).willReturn(List.of());
            given(cosmeticRepository.findById(cosmeticId)).willReturn(Optional.of(cosmetic));
            given(cosmetic.getTokenPrice()).willReturn(tokenPrice);
            given(userRepository.findById(userId)).willReturn(Optional.of(user));
            given(user.getTokenBalance()).willReturn(userBalance);

            // Act
            UserCosmetic result = sut.purchaseCosmetic(userId, cosmeticId);

            // Assert
            assertThat(result).isNotNull();
            verify(user).deductTokens(tokenPrice);
            verify(userRepository).save(user);
            verify(userCosmeticRepository).save(any(UserCosmetic.class));
        }

        @Test
        void shouldThrowExceptionWhenUserAlreadyOwnsCosmetic() {
            // Arrange
            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId)).willReturn(List.of(userCosmeticA));

            // Act & Assert
            assertThatThrownBy(() -> sut.purchaseCosmetic(userId, cosmeticId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("User already owns this cosmetic.");

            verify(cosmeticRepository, never()).findById(any());
            verify(userRepository, never()).findById(any());
        }

        @Test
        void shouldThrowExceptionWhenCosmeticNotFound() {
            // Arrange
            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId)).willReturn(List.of());
            given(cosmeticRepository.findById(cosmeticId)).willReturn(Optional.empty());
            given(cosmeticId.notFound()).willReturn(new NotFoundException("Cosmetic not found"));

            // Act & Assert
            assertThatThrownBy(() -> sut.purchaseCosmetic(userId, cosmeticId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Cosmetic not found");

            verify(userRepository, never()).findById(any());
        }

        @Test
        void shouldThrowExceptionWhenUserNotFound() {
            // Arrange
            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId)).willReturn(List.of());
            given(cosmeticRepository.findById(cosmeticId)).willReturn(Optional.of(cosmetic));
            given(userRepository.findById(userId)).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> sut.purchaseCosmetic(userId, cosmeticId))
                    .isInstanceOf(RuntimeException.class);
            verify(user, never()).deductTokens(anyInt());
            verify(userCosmeticRepository, never()).save(any());
        }


        @Test
        void shouldThrowExceptionWhenUserHasInsufficientTokens() {
            // Arrange
            int tokenPrice = 500;
            int userBalance = 100;

            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId)).willReturn(List.of());
            given(cosmeticRepository.findById(cosmeticId)).willReturn(Optional.of(cosmetic));
            given(cosmetic.getTokenPrice()).willReturn(tokenPrice);
            given(userRepository.findById(userId)).willReturn(Optional.of(user));
            given(user.getTokenBalance()).willReturn(userBalance);

            // Act & Assert
            assertThatThrownBy(() -> sut.purchaseCosmetic(userId, cosmeticId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("User does not have enough tokens to purchase this cosmetic.");

            verify(user, never()).deductTokens(anyInt());
            verify(userCosmeticRepository, never()).save(any());
        }

        @Test
        void shouldPurchaseCosmeticWhenUserHasExactTokenAmount() {
            // Arrange
            int tokenPrice = 500;
            int userBalance = 500;

            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId)).willReturn(List.of());
            given(cosmeticRepository.findById(cosmeticId)).willReturn(Optional.of(cosmetic));
            given(cosmetic.getTokenPrice()).willReturn(tokenPrice);
            given(userRepository.findById(userId)).willReturn(Optional.of(user));
            given(user.getTokenBalance()).willReturn(userBalance);

            // Act
            UserCosmetic result = sut.purchaseCosmetic(userId, cosmeticId);

            // Assert
            assertThat(result).isNotNull();
            verify(user).deductTokens(tokenPrice);
            verify(userRepository).save(user);
            verify(userCosmeticRepository).save(any(UserCosmetic.class));
        }

    }

    @Nested
    class UpdateCosmeticActiveStateTests {

        @Test
        void shouldActivateCosmeticAndDeactivateOthersOfSameType() {
            CosmeticType type = CosmeticType.AVATAR_FRAME;

            given(cosmeticRepository.findById(cosmeticId))
                    .willReturn(Optional.of(cosmetic));
            given(cosmetic.getCosmeticType()).willReturn(type);
            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId))
                    .willReturn(List.of(userCosmeticA));
            given(userCosmeticA.isActive()).willReturn(false);

            UserCosmetic result =
                    sut.updateCosmeticActiveState(userId, cosmeticId, true);

            assertThat(result).isEqualTo(userCosmeticA);

            verify(userCosmeticRepository)
                    .deactivateAllByUserAndType(userId, type);
            verify(userCosmeticA).updateActive(true);
            verify(userCosmeticRepository).save(userCosmeticA);
        }

        @Test
        void shouldNotDeactivateOthersWhenCosmeticAlreadyActive() {
            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId))
                    .willReturn(List.of(userCosmeticA));
            given(userCosmeticA.isActive()).willReturn(true);

            sut.updateCosmeticActiveState(userId, cosmeticId, false);

            verify(userCosmeticRepository, never())
                    .deactivateAllByUserAndType(any(), any());
            verify(userCosmeticA).updateActive(false);
            verify(userCosmeticRepository).save(userCosmeticA);
        }

        @Test
        void shouldThrowWhenCosmeticNotFound() {
            given(cosmeticRepository.findById(cosmeticId))
                    .willReturn(Optional.empty());
            given(cosmeticId.notFound())
                    .willReturn(new NotFoundException("Cosmetic not found"));

            assertThatThrownBy(() ->
                    sut.updateCosmeticActiveState(userId, cosmeticId, true))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessage("Cosmetic not found");
        }

        @Test
        void shouldThrowWhenUserDoesNotOwnCosmetic() {
            given(cosmeticRepository.findById(cosmeticId))
                    .willReturn(Optional.of(cosmetic));
            given(userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId))
                    .willReturn(List.of());

            assertThatThrownBy(() ->
                    sut.updateCosmeticActiveState(userId, cosmeticId, true))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("User does not own this cosmetic.");
        }
    }
}