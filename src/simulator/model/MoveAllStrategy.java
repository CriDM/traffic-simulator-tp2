package simulator.model;

import java.util.ArrayList;
import java.util.List;

public class MoveAllStrategy implements DequeuingStrategy {

    @Override
    public List<Vehicle> dequeue(List<Vehicle> q) {
        return new ArrayList<>(q); // Ritorna una copia della lista per rimuovere tutti i veicoli
    }
}
