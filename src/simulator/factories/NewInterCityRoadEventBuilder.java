package simulator.factories;

import org.json.JSONObject;

import simulator.model.Event;
import simulator.model.NewInterCityRoadEvent;
import simulator.model.Weather;

public class NewInterCityRoadEventBuilder extends Builder<Event> {

	public NewInterCityRoadEventBuilder() {
		super("new_inter_city_road", "Creates a new intercity road connecting two junctions.");
		// TODO Auto-generated constructor stub
	}

	@Override
	protected Event create_instance(JSONObject data) {
		int time = data.getInt("time");
		String id = data.getString("id");
		String src = data.getString("src");
		String dest = data.getString("dest");
		int length = data.getInt("length");
		int co2limit = data.getInt("co2limit");
		int maxspeed = data.getInt("maxspeed");
		Weather weather = Weather.valueOf(data.getString("weather").toUpperCase());

		return new NewInterCityRoadEvent(time, id, src, dest, length, co2limit, maxspeed, weather);
	}
	
	
	@Override
	protected void fill_in_data(JSONObject data) {
	    data.put("time", 1);
	    data.put("id", "r1");
	    data.put("src", "j1");
	    data.put("dest", "j2");
	    data.put("length", 1000);
	    data.put("co2limit", 500);
	    data.put("maxspeed", 100);
	    data.put("weather", "SUNNY");
	}


}
