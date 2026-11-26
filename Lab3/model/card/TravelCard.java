package model.card;

import java.time.LocalDate;

public abstract class TravelCard {
    private final String id;
    private final CardCategory category;
    private final CardType type;
    private boolean readable = true;

    public TravelCard(String id, CardCategory category, CardType type) {
        this.id = id;
        this.category = category;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public CardCategory getCategory() {
        return category;
    }

    public CardType getType() {
        return type;
    }

    public boolean isReadable() {
        return readable;
    }

    public void setReadable(boolean readable) {
        this.readable = readable;
    }

    public abstract boolean use(LocalDate currentDate, double fare);

    public abstract String getDetails();

    @Override
    public String toString() {
        return id + " | " + category + " | " + type + " | " + getDetails();
    }
}
