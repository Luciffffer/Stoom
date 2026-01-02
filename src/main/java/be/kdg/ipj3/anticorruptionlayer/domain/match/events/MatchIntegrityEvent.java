package be.kdg.ipj3.anticorruptionlayer.domain.match.events;

import be.kdg.ipj3.anticorruptionlayer.domain.DomainEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;

public final class MatchIntegrityEvent extends DomainEvent {
    private final MatchId matchId;
    private final boolean hasIntegrityViolation;
    private final String integrityViolation;

    public MatchIntegrityEvent(MatchId matchId, boolean hasIntegrityViolation, String integrityViolation) {
        super();
        this.matchId = matchId;
        this.hasIntegrityViolation = hasIntegrityViolation;
        this.integrityViolation = integrityViolation;
    }

    public MatchId getMatchId() {
        return matchId;
    }

    public boolean getHasIntegrityViolation() {
        return hasIntegrityViolation;
    }

    public String getIntegrityViolation() {
        return integrityViolation;
    }
}