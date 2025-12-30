package be.kdg.ipj3.anticorruptionlayer.domain.match.events;


import be.kdg.ipj3.anticorruptionlayer.domain.DomainEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchResult;

public final class MatchFinishedEvent extends DomainEvent {

    private final MatchId matchId;
    private final MatchResult result;
    private final String finalFen;

    public MatchFinishedEvent(
            final MatchId matchId,
            final MatchResult result,
            final String finalFen
    ) {
        super();
        this.matchId = matchId;
        this.result = result;
        this.finalFen = finalFen;
    }

    public MatchId getMatchId() {
        return matchId;
    }

    public MatchResult getResult() {
        return result;
    }

    public String getFinalFen() {
        return finalFen;
    }

}
