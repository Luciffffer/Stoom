package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void shouldCreateValidCategory() {
        // Arrange & Act
        var category = new Category("action");

        // Assert
        assertThat(category.name()).isEqualTo("action");
    }

    @Test
    void shouldNormalizeToLowerCase() {
        // Arrange & Act
        var category = new Category("ACTION");

        // Assert
        assertThat(category.name()).isEqualTo("action");
    }

    @Test
    void shouldTrimWhitespace() {
        // Arrange & Act
        var category = new Category("  adventure  ");

        // Assert
        assertThat(category.name()).isEqualTo("adventure");
    }

    @Test
    void shouldNormalizeAndTrimTogether() {
        // Arrange & Act
        var category = new Category("  RPG  ");

        // Assert
        assertThat(category.name()).isEqualTo("rpg");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void shouldRejectNullOrBlankName(String name) {
        // Act & Assert
        assertThatThrownBy(() -> new Category(name))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category name cannot be null or blank");
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "x", "a"})
    void shouldRejectNameTooShort(String name) {
        // Act & Assert
        assertThatThrownBy(() -> new Category(name))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category name cannot be less than 3 or more than 35 characters");
    }

    @Test
    void shouldRejectNameTooLong() {
        // Arrange
        String longName = "a".repeat(36);

        // Act & Assert
        assertThatThrownBy(() -> new Category(longName))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category name cannot be less than 3 or more than 35 characters");
    }

    @Test
    void shouldAcceptMinimumLength() {
        // Arrange & Act
        var category = new Category("abc");

        // Assert
        assertThat(category.name()).isEqualTo("abc");
    }

    @Test
    void shouldAcceptMaximumLength() {
        // Arrange
        String maxName = "a".repeat(35);

        // Act
        var category = new Category(maxName);

        // Assert
        assertThat(category.name()).hasSize(35);
    }

    @Test
    void shouldValidateAfterNormalization() {
        // Arrange - after trim this becomes "ab" (too short)
        String name = "  ab  ";

        // Act & Assert
        assertThatThrownBy(() -> new Category(name))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category name cannot be less than 3 or more than 35 characters");
    }

    @Test
    void shouldSupportRecordEquality() {
        // Arrange
        var category1 = new Category("action");
        var category2 = new Category("action");
        var category3 = new Category("rpg");

        // Assert
        assertThat(category1).isEqualTo(category2);
        assertThat(category1).isNotEqualTo(category3);
        assertThat(category1.hashCode()).isEqualTo(category2.hashCode());
    }

    @Test
    void shouldSupportRecordToString() {
        // Arrange
        var category = new Category("puzzle");

        // Assert
        assertThat(category.toString()).contains("puzzle");
    }

}