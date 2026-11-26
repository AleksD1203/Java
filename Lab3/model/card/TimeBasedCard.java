package model.card;

import java.time.LocalDate;

public class TimeBasedCard extends TravelCard {
    public enum ValidityPeriod {
        TEN_DAYS,
        MONTH
    }

    private final LocalDate issuedDate;
    private final LocalDate expirationDate;

    public TimeBasedCard(String id, CardCategory category, LocalDate issuedDate, ValidityPeriod period) {
        super(id, category, CardType.TIME_BASED);
        this.issuedDate = issuedDate;
        if (period == ValidityPeriod.TEN_DAYS) {
            this.expirationDate = issuedDate.plusDays(10);
        } else {
            this.expirationDate = issuedDate.plusMonths(1);
        }
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    @Override
    public boolean use(LocalDate currentDate, double fare) {
        return !currentDate.isBefore(issuedDate) && !currentDate.isAfter(expirationDate);
    }

    @Override
    public String getDetails() {
        return "valid until " + expirationDate;
    }
}
