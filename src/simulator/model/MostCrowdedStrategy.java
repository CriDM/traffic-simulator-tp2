package simulator.model;

import java.util.List;

public class MostCrowdedStrategy implements LightSwitchingStrategy {
    private int timeSlot;

    public MostCrowdedStrategy(int timeSlot) {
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
            // Se tutti i semafori sono rossi, seleziona la strada con la coda più lunga
            int maxQueueSize = -1, selectedIndex = -1;
            for (int i = 0; i < qs.size(); i++) {
                if (qs.get(i).size() > maxQueueSize) {
                    maxQueueSize = qs.get(i).size();
                    selectedIndex = i;
                }
            }
            return selectedIndex;
        }

        if (currTime - lastSwitchingTime < timeSlot) {
            return currGreen; // Mantieni il semaforo attuale se non è ancora il momento di cambiarlo
        }

        // Cerca la strada con la coda più lunga, partendo da quella successiva in ordine circolare
        int maxQueueSize = -1, selectedIndex = currGreen;
        for (int i = 0; i < qs.size(); i++) {
            int index = (currGreen + 1 + i) % qs.size();
            if (qs.get(index).size() > maxQueueSize) {
                maxQueueSize = qs.get(index).size();
                selectedIndex = index;
            }
        }

        return selectedIndex;
    }
}
