package be.kdg.ipj3.platform.backend.game.common.domain;

import com.fasterxml.jackson.annotation.JsonValue;
import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;

@ValueObject
public record Money(BigDecimal amount) {
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public static Money of(final int amount) {
        return new Money(BigDecimal.valueOf(amount));
    }

    public Money add(final Money money) {
        return new Money(this.amount.add(money.amount));
    }

    public Money multiply(final int amount) {
        return new Money(this.amount.multiply(BigDecimal.valueOf(amount)));
    }

    /**
     * serialize this Money object as a plain number instead of extra amount field
     */
    @JsonValue
    public BigDecimal toJson() {
        return amount;
    }

    public boolean isEqual(Money other) {
        return this.amount.compareTo(other.amount) == 0; // works with BigDecimal
    }

    public long toCents() {
        return amount
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValue();
    }

    public boolean isNegative() {
        return amount.compareTo(BigDecimal.ZERO) < 0;
    }

    public boolean isZero() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isPositive() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

}