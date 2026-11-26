package model.card;

import java.time.LocalDate;

public class TripBasedCard extends TravelCard {
    public enum TripPack {
        FIVE(5),
        TEN(10);

        private final int count;

        TripPack(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }
    }

    private int remainingTrips;

    public TripBasedCard(String id, CardCategory category, TripPack pack) {
        super(id, category, CardType.TRIP_BASED);
        this.remainingTrips = pack.getCount();
    }

    public int getRemainingTrips() {
        return remainingTrips;
    }

    @Override
    public boolean use(LocalDate currentDate, double fare) {
        if (remainingTrips <= 0) {
            return false;
        }
        remainingTrips--;
        return true;
    }

    @Override
    public String getDetails() {
        return "trips left: " + remainingTrips;
    }
}
