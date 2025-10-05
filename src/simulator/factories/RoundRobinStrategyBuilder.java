package simulator.factories;

import org.json.JSONObject;

import simulator.model.LightSwitchingStrategy;
import simulator.model.RoundRobinStrategy;

public class RoundRobinStrategyBuilder extends Builder<LightSwitchingStrategy> {

	public RoundRobinStrategyBuilder( ) {
		super("round_robin_lss", "Light switching strategy that cyclically switches between incoming roads.");
		// TODO Auto-generated constructor stub
	}

	@Override
	public JSONObject get_info() {
		JSONObject info = new JSONObject();
		info.put("type", get_type_tag());
		return info;
	}

	@Override
	protected LightSwitchingStrategy create_instance(JSONObject data) {

		int timeslot = data.optInt("timeslot", 1);
		return new RoundRobinStrategy(timeslot);
	}
	
	
	@Override
	protected void fill_in_data(JSONObject data) {
	    data.put("timeslot", 5);
	}

}