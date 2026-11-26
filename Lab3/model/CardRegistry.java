package model;

import model.card.AccumulativeCard;
import model.card.CardCategory;
import model.card.TimeBasedCard;
import model.card.TravelCard;
import model.card.TripBasedCard;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CardRegistry {
    private final Map<String, TravelCard> cards = new LinkedHashMap<>();
    private int counter = 1;

    private String generateId() {
        return String.format("CARD-%04d", counter++);
    }

    public TimeBasedCard issueTimeBasedCard(
            CardCategory category,
            LocalDate issuedDate,
            TimeBasedCard.ValidityPeriod period
    ) {
        String id = generateId();
        TimeBasedCard card = new TimeBasedCard(id, category, issuedDate, period);
        cards.put(id, card);
        return card;
    }

    public TripBasedCard issueTripBasedCard(CardCategory category, TripBasedCard.TripPack pack) {
        String id = generateId();
        TripBasedCard card = new TripBasedCard(id, category, pack);
        cards.put(id, card);
        return card;
    }

    public AccumulativeCard issueAccumulativeCard(CardCategory category, double initialBalance) {
        if (category != CardCategory.REGULAR) {
            throw new IllegalArgumentException("Accumulative card can only be REGULAR");
        }
        String id = generateId();
        AccumulativeCard card = new AccumulativeCard(id, initialBalance);
        cards.put(id, card);
        return card;
    }

    public TravelCard findById(String id) {
        if (id == null) {
            return null;
        }
        return cards.get(id);
    }

    public boolean isRegistered(String id) {
        return id != null && cards.containsKey(id);
    }

    public List<TravelCard> getAllCards() {
        return new ArrayList<>(cards.values());
    }
}
