package simulator.model;

import java.util.ArrayList;
import java.util.List;

public class MoveFirstStrategy implements DequeuingStrategy {

    @Override
    public List<Vehicle> dequeue(List<Vehicle> q) {
        List<Vehicle> dequeuedVehicles = new ArrayList<>();
        if (!q.isEmpty()) {
            dequeuedVehicles.add(q.get(0)); // Estrae il primo veicolo della coda
        }
        return dequeuedVehicles;
    }
}
