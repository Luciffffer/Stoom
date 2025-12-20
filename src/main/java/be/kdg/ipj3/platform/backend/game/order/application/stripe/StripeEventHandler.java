package be.kdg.ipj3.platform.backend.game.order.application.stripe;

import be.kdg.ipj3.platform.backend.game.order.application.OrderService;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderId;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderStatus;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.ApiResource;
import com.stripe.net.Webhook;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.ApiResource;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Component
public class StripeEventHandler {


    private static final Logger log = LogManager.getLogger(StripeEventHandler.class);

    private String webhookSecret;
    private final OrderService orderService;

    public StripeEventHandler(StripeConfig stripeConfig, OrderService orderService) {
        this.webhookSecret = stripeConfig.getWebhookSecret();
        this.orderService = orderService;
    }

    public void handleEvent(String payload, String sigHeader) throws SignatureVerificationException {

        Event event;
        // Parse the event
        event = parseEvent(payload, sigHeader);

        // Deserialize the event data object
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        StripeObject stripeObject = null;

        if (dataObjectDeserializer.getObject().isPresent()) {
            stripeObject = dataObjectDeserializer.getObject().get();
        } else {  // Deserialization failed, probably due to an API version mismatch.
            log.warn("Failed to deserialize Stripe event object, eventId {}, apiVersion {}, sdkVersion {}",  event.getId(), event.getApiVersion(),  com.stripe.Stripe.VERSION);
        }

        log.info("Stripe received event type {} id {}",  event.getType(), event.getId());

        // Handle supported events
        switch (event.getType()) {
            case "checkout.session.completed" -> {
                if (stripeObject instanceof Session session) {
                    handleOrderStatusUpdate(session, OrderStatus.PAID);
                }
            }
            case "checkout.session.expired" -> {
                if (stripeObject instanceof Session session) {
                    handleOrderStatusUpdate(session, OrderStatus.CANCELED);
                }
            }
            case "payment_intent.payment_failed" -> {
                if (stripeObject instanceof Session session) {
                    handleOrderStatusUpdate(session, OrderStatus.FAILED);
                }
            }
        }
    }

    private Event parseEvent(String payload, String sigHeader) throws SignatureVerificationException {
        Event event = null;

        if(webhookSecret == null || webhookSecret.isEmpty()) {
            log.warn("Stripe webhook secret is not set! Cannot verify webhook signatures. Please check your configuration. (see docs/stripe_setup.md)");
        }

        try {
            event = ApiResource.GSON.fromJson(payload, Event.class);
        } catch (Exception e) {
            log.warn("Invalid JSON payload received from Stripe", "payload", payload);
            throw new IllegalArgumentException("Invalid JSON payload", e);
        }

        // Only verify the event if both endpointSecret and sigHeader are present
        if (webhookSecret != null && sigHeader != null) {
            try {
                event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            } catch (SignatureVerificationException e) {
                log.warn("Invalid Stripe signature");
                throw e;
            }
        } else {
            log.warn("Skipping signature verification because endpointSecret or sigHeader is missing", "endpointSecretPresent", webhookSecret != null, "sigHeaderPresent", sigHeader != null);
        }

        return event;
    }


    private void handleOrderStatusUpdate(Session session, OrderStatus orderstatus) {
        if (session.getMetadata() == null) return;

        String orderIdStr = session.getMetadata().get("orderId");
        if (orderIdStr == null) return;

        OrderId orderId = OrderId.fromString(orderIdStr);
        orderService.updateOrderPaymentStatus(orderId, orderstatus);
    }
}
