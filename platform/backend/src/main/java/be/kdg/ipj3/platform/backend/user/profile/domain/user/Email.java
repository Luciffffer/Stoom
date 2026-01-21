package be.kdg.ipj3.platform.backend.user.profile.domain.user;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

@ValueObject
public record Email(String email) {
    public Email {
        Assert.hasText(email, "Email must not be empty");

        // Here we normalize the email by trimming whitespace and converting to lowercase
        String normalizedEmail = email.trim().toLowerCase();

        Assert.isTrue(normalizedEmail.matches("^[\\w-.]+@([\\w-]+\\.)+[a-zA-Z]{2,}$"), "Email format is invalid");

        email = normalizedEmail;
    }
}