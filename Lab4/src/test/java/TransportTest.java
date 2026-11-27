import org.junit.jupiter.api.Test;
import passenger.Firefighter;
import passenger.Human;
import passenger.Policeman;
import road.Road;
import vehicle.Bus;
import vehicle.FireTruck;
import vehicle.PoliceCar;
import vehicle.Taxi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TransportTest {

    @Test
    void busCanCarryAnyPassengerType() {
        Bus bus = new Bus(5);
        bus.board(new Human("Oleh"));
        bus.board(new Firefighter("Ivan"));
        bus.board(new Policeman("Dmytro"));

        assertEquals(5, bus.getMaxSeats());
        assertEquals(3, bus.getOccupiedSeats());
    }

    @Test
    void taxiCanCarryAnyPassengerType() {
        Taxi taxi = new Taxi(3);
        taxi.board(new Human("Anna"));
        taxi.board(new Firefighter("Petro"));
        taxi.board(new Policeman("Serhii"));

        assertEquals(3, taxi.getOccupiedSeats());
    }

    @Test
    void policeCarCarriesPolicemen() {
        PoliceCar policeCar = new PoliceCar(2);
        Policeman p1 = new Policeman("Andrii");
        Policeman p2 = new Policeman("Maksym");

        policeCar.board(p1);
        policeCar.board(p2);

        assertEquals(2, policeCar.getOccupiedSeats());
    }

    @Test
    void fireTruckCarriesFirefighters() {
        FireTruck fireTruck = new FireTruck(4);
        fireTruck.board(new Firefighter("Taras"));
        fireTruck.board(new Firefighter("Bohdan"));

        assertEquals(2, fireTruck.getOccupiedSeats());
    }

    @Test
    void boardingWhenFullThrowsException() {
        Taxi taxi = new Taxi(1);
        taxi.board(new Human("Olena"));

        assertThrows(IllegalStateException.class, () -> taxi.board(new Human("Viktor")));
    }

    @Test
    void boardingSamePassengerTwiceThrowsException() {
        Bus bus = new Bus(10);
        Human passenger = new Human("Ihor");
        bus.board(passenger);

        assertThrows(IllegalArgumentException.class, () -> bus.board(passenger));
    }

    @Test
    void disembarkRemovesPassenger() {
        PoliceCar policeCar = new PoliceCar(2);
        Policeman officer = new Policeman("Denys");
        policeCar.board(officer);
        policeCar.disembark(officer);

        assertEquals(0, policeCar.getOccupiedSeats());
    }

    @Test
    void disembarkMissingPassengerThrowsException() {
        FireTruck fireTruck = new FireTruck(2);
        fireTruck.board(new Firefighter("Roman"));

        assertThrows(IllegalArgumentException.class,
                () -> fireTruck.disembark(new Firefighter("Yurii")));
    }

    @Test
    void roadCountsAllHumansAcrossDifferentVehicles() {
        Bus bus = new Bus(20);
        bus.board(new Human("Kateryna"));
        bus.board(new Firefighter("Mykola"));
        bus.board(new Policeman("Artem"));

        Taxi taxi = new Taxi(4);
        taxi.board(new Human("Mariia"));

        PoliceCar policeCar = new PoliceCar(2);
        policeCar.board(new Policeman("Vladyslav"));
        policeCar.board(new Policeman("Yevhen"));

        FireTruck fireTruck = new FireTruck(6);
        fireTruck.board(new Firefighter("Oleksii"));

        Road road = new Road();
        road.addCarToRoad(bus);
        road.addCarToRoad(taxi);
        road.addCarToRoad(policeCar);
        road.addCarToRoad(fireTruck);

        assertEquals(7, road.getCountOfHumans());
    }
}
