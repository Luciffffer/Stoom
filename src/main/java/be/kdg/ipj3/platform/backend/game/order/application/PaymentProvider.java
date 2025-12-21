package be.kdg.ipj3.platform.backend.game.order.application;
import be.kdg.ipj3.platform.backend.game.order.application.dtos.CheckoutSessionDto;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.exception.PaymentException;


public interface PaymentProvider {
   CheckoutSessionDto createCheckoutSession(Order order, String gameTitle) throws PaymentException;
}
