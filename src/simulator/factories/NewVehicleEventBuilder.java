package simulator.factories;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.model.Event;
import simulator.model.NewVehicleEvent;

public class NewVehicleEventBuilder extends Builder<Event> {

	public NewVehicleEventBuilder() {
		super("new_vehicle", "Creates a new vehicle with a specified itinerary, max speed, and contamination class.");
		// TODO Auto-generated constructor stub
	}

	@Override
	protected Event create_instance(JSONObject data) {

		int time = data.getInt("time");
		String id = data.getString("id");
		int maxspeed = data.getInt("maxspeed");
		int contClass = data.getInt("class");
		JSONArray it = data.getJSONArray("itinerary");
		List<String> itinerary = new ArrayList<String>();
		for (int i = 0; i < it.length(); i++) {
			itinerary.add(it.getString(i));
		}
		return new NewVehicleEvent(time, id, maxspeed, contClass, itinerary);
	}
	
	
	@Override
	protected void fill_in_data(JSONObject data) {
	    data.put("time", 1);
	    data.put("id", "v1");
	    data.put("maxspeed", 100);
	    data.put("class", 3);
	    JSONArray itinerary = new JSONArray();
	    itinerary.put("j1");
	    itinerary.put("j2");
	    data.put("itinerary", itinerary);
	}


}
