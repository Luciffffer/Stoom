package be.kdg.ipj3.platform.backend.common.domain;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class DomainEventPublisher {

    private final ApplicationEventPublisher publisher;

    public DomainEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishEvents(AggregateRoot aggregateRoot) {
        aggregateRoot.getDomainEvents().forEach(this::publishEvent);
        aggregateRoot.clearDomainEvents();
    }

    public void publishEvents(Iterable<? extends AggregateRoot> aggregates) {
        aggregates.forEach(this::publishEvents);
    }

    private void publishEvent(DomainEvent domainEvent) {
        publisher.publishEvent(domainEvent);
    }

}
