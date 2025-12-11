package be.kdg.ipj3.platform.backend.user.profile.domain.user;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

@ValueObject
public record Username(String username) {
    public Username {
        Assert.hasText(username, "Username must not be empty");
        Assert.isTrue(username.length() >= 3 && username.length() <= 20, "Username must be between 3 and 20 characters");
        Assert.isTrue(username.matches("^[a-zA-Z0-9._-]+$"),
                "Username contains invalid characters. Only letters, numbers, ., _, - are allowed");
    }
}