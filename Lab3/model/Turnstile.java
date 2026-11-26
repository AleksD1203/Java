package model;

import model.card.CardType;
import model.card.TravelCard;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class Turnstile {
    public enum PassResult {
        ALLOWED,
        UNREADABLE,
        NOT_REGISTERED,
        EXPIRED_OR_NO_CREDITS
    }

    private final CardRegistry registry;
    private final double fare;
    private int totalAllowed;
    private int totalDenied;
    private final Map<CardType, Integer> allowedByType = new EnumMap<>(CardType.class);
    private final Map<CardType, Integer> deniedByType = new EnumMap<>(CardType.class);

    public Turnstile(CardRegistry registry, double fare) {
        this.registry = registry;
        this.fare = fare;
        for (CardType type : CardType.values()) {
            allowedByType.put(type, 0);
            deniedByType.put(type, 0);
        }
    }

    public double getFare() {
        return fare;
    }

    public PassResult checkCard(TravelCard card) {
        return checkCard(card, LocalDate.now());
    }

    public PassResult checkCard(TravelCard card, LocalDate currentDate) {
        if (card == null || !card.isReadable()) {
            totalDenied++;
            return PassResult.UNREADABLE;
        }
        if (!registry.isRegistered(card.getId())) {
            totalDenied++;
            deniedByType.put(card.getType(), deniedByType.get(card.getType()) + 1);
            return PassResult.NOT_REGISTERED;
        }
        if (card.use(currentDate, fare)) {
            totalAllowed++;
            allowedByType.put(card.getType(), allowedByType.get(card.getType()) + 1);
            return PassResult.ALLOWED;
        }
        totalDenied++;
        deniedByType.put(card.getType(), deniedByType.get(card.getType()) + 1);
        return PassResult.EXPIRED_OR_NO_CREDITS;
    }

    public int getTotalAllowed() {
        return totalAllowed;
    }

    public int getTotalDenied() {
        return totalDenied;
    }

    public Map<CardType, Integer> getAllowedByType() {
        return Collections.unmodifiableMap(allowedByType);
    }

    public Map<CardType, Integer> getDeniedByType() {
        return Collections.unmodifiableMap(deniedByType);
    }
}
