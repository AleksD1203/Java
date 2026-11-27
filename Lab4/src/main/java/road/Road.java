package road;

import passenger.Human;
import vehicle.Vehicle;

import java.util.ArrayList;
import java.util.List;

public class Road {
    public List<Vehicle<? extends Human>> carsInRoad = new ArrayList<>();

    public int getCountOfHumans() {
        int total = 0;
        for (Vehicle<? extends Human> vehicle : carsInRoad) {
            total += vehicle.getOccupiedSeats();
        }
        return total;
    }

    public void addCarToRoad(Vehicle<? extends Human> vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null");
        }
        carsInRoad.add(vehicle);
    }
}
