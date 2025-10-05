package simulator.factories;

import org.json.JSONObject;

import simulator.model.DequeuingStrategy;
import simulator.model.MoveFirstStrategy;

public class MoveFirstStrategyBuilder extends Builder<DequeuingStrategy> {

	public MoveFirstStrategyBuilder() {
		super("move_first_dqs", "Dequeuing strategy that moves the first vehicle from the queue.");
	}

	@Override
	protected DequeuingStrategy create_instance(JSONObject data) {
		
		return new MoveFirstStrategy();
	}

	@Override
	protected void fill_in_data(JSONObject data) {
		// Nessun parametro addizionale richiesto, data resterà vuoto.
	}

}
