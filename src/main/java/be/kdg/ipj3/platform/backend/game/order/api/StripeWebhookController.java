package be.kdg.ipj3.platform.backend.game.order.api;

import be.kdg.ipj3.platform.backend.game.order.application.stripe.StripeEventHandler;
import com.stripe.exception.SignatureVerificationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class StripeWebhookController {

    private static final Logger log = LogManager.getLogger(StripeWebhookController.class);
    private final StripeEventHandler stripeEventHandler;


    public StripeWebhookController(StripeEventHandler stripeEventHandler) {
        this.stripeEventHandler = stripeEventHandler;
    }

    @PostMapping("/stripe")
    public ResponseEntity<String> handleStripeWebhook(@RequestBody String payload,
                                                      @RequestHeader("Stripe-Signature") String sigHeader) {

        try {
//            var event = stripeEventHandler.parseEvent(payload, sigHeader);
            stripeEventHandler.handleEvent(payload, sigHeader);
            return ResponseEntity.ok("Received");
        } catch (SignatureVerificationException e) {
            log.warn("Invalid JSON payload received from Stripe", payload, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }
    }

}
