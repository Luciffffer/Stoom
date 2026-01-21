package be.kdg.ipj3.tictactoe.backend.domain.common;

import java.util.ArrayList;
import java.util.List;

public abstract class AggregateRoot {
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    // Getters
    public List<DomainEvent> getDomainEvents() {
        return new ArrayList<>(domainEvents);
    }

    // Methods to manage domain events
    protected void addDomainEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
}
