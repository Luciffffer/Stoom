package be.kdg.ipj3.chess.backend.application.user;

import be.kdg.ipj3.chess.backend.domain.user.User;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.domain.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;

@Service
@Transactional
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public User createOrUpdateUser(
            UserId userId,
            String displayName,
            URI profilePictureUrl
    ) {
        var user = users.findById(userId);

        if (user.isPresent()) {
            var existingUser = user.get();
            existingUser.updateData(displayName, profilePictureUrl);
            users.save(existingUser);
            return existingUser;
        } else {
            var newUser = new User(
                    userId,
                    displayName,
                    profilePictureUrl
            );
            users.save(newUser);
            return newUser;
        }
    }

}
