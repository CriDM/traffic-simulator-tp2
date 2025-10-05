package simulator.factories;

import org.json.JSONObject;

import simulator.model.LightSwitchingStrategy;
import simulator.model.MostCrowdedStrategy;

public class MostCrowdedStrategyBuilder extends Builder<LightSwitchingStrategy> {

    public MostCrowdedStrategyBuilder() {
    	super("most_crowded_lss", "Light switching strategy that prioritizes the most crowded incoming road.");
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
        return new MostCrowdedStrategy(timeslot);
    }
    
    
    @Override
    protected void fill_in_data(JSONObject data) {
        data.put("timeslot", 5);
    }

}