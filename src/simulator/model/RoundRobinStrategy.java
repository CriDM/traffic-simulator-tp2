package simulator.model;

import java.util.List;

public class RoundRobinStrategy implements LightSwitchingStrategy {
    private int timeSlot;

    public RoundRobinStrategy(int timeSlot) {
        if (timeSlot < 1) {
            throw new IllegalArgumentException("Time slot must be greater than zero.");
        }
        this.timeSlot = timeSlot;
    }

    @Override
    public int chooseNextGreen(List<Road> roads, List<List<Vehicle>> qs, int currGreen, int lastSwitchingTime, int currTime) {
        if (roads.isEmpty()) {
            return -1; // Nessuna strada, tutti i semafori rimangono rossi
        }

        if (currGreen == -1) {
            return 0; // Se tutti i semafori sono rossi, assegna il verde alla prima strada
        }

        if (currTime - lastSwitchingTime < timeSlot) {
            return currGreen; // Mantieni il semaforo verde attuale
        }

        // Passa alla strada successiva in modo circolare
        return (currGreen + 1) % roads.size();
    }
}
