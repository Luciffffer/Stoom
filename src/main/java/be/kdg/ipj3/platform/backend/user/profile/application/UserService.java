package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {


    public User sync(UserId userId, String email) {
        User existingUser = getById(userId);
        if (existingUser != null) {

            existingUser.sync(email);



            return existingUser;
        } else {
            return create(userId, email);
        }
    }

    private User create(UserId userId, String email) {
        var newUser = User.create(userId, email);
        // Persist the new user to the database if needed

        return newUser;

    }

    public User getById(UserId userId) {
        // Implementation to retrieve user by ID
        return null; // Placeholder
    }

    public void save(final User user) {
        // Implementation to save user to the database
    }
}
