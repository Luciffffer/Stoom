package be.kdg.ipj3.platform.backend.user.profile.domain.user;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

@ValueObject
public record Name(String firstName, String lastName) {
    public Name {
        Assert.notNull(firstName, "First name cannot be null");
        Assert.notNull(lastName, "Last name cannot be null");
        Assert.isTrue(firstName.length() >= 2 && firstName.length() <= 30, "First name must be between 2 and 30 characters");
        Assert.isTrue(lastName.length() >= 2 && lastName.length() <= 30, "Last name must be between 2 and 30 characters");
    }
}