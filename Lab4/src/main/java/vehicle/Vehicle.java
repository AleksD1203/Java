package vehicle;

import passenger.Human;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Vehicle<T extends Human> {
    private final int maxSeats;
    private final List<T> passengers = new ArrayList<>();

    public Vehicle(int maxSeats) {
        if (maxSeats <= 0) {
            throw new IllegalArgumentException("Max seats must be positive");
        }
        this.maxSeats = maxSeats;
    }

    public int getMaxSeats() {
        return maxSeats;
    }

    public int getOccupiedSeats() {
        return passengers.size();
    }

    public List<T> getPassengers() {
        return Collections.unmodifiableList(passengers);
    }

    public void board(T passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger cannot be null");
        }
        if (passengers.size() >= maxSeats) {
            throw new IllegalStateException("No free seats available");
        }
        if (passengers.contains(passenger)) {
            throw new IllegalArgumentException("Passenger is already in the vehicle");
        }
        passengers.add(passenger);
    }

    public void disembark(T passenger) {
        if (passenger == null || !passengers.remove(passenger)) {
            throw new IllegalArgumentException("Passenger is not in the vehicle");
        }
    }
}
