package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.events.AddTokensToUserEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@Transactional
public class UserEventListener {

    private static final Logger log = LogManager.getLogger(UserEventListener.class);
    private final UserRepository userRepository;


    public UserEventListener(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleAddTokensToUserEvent(AddTokensToUserEvent event) {
        log.info("Received AddTokensToUserEvent for userId {} with amount {}", event.getUserId().id(), event.getAmount());
        if(event.getAmount() <= 0) {
            log.error("Amount of tokens to be added is less or equal to zero");
            throw new IllegalArgumentException("Token amount must be positive");
        }
        // see if user exists and add tokens
        User user = userRepository.findById(event.getUserId()).orElseThrow(event.getUserId()::notFound);

        user.addTokens(event.getAmount());
        log.info("Adding tokens to user {}", user.getUsername());
        userRepository.save(user);
    }
}
