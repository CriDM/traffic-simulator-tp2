package simulator.factories;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import simulator.model.Event;
import simulator.model.SetWeatherEvent;
import simulator.model.Weather;
import simulator.misc.Pair;

public class SetWeatherEventBuilder extends Builder<Event> {

    public SetWeatherEventBuilder() {
    	super("set_weather", "Changes the weather conditions of the specified roads.");
    }

    @Override
    protected Event create_instance(JSONObject data) {
        int time = data.getInt("time"); // Ottiene il tempo dell'evento

        // Lista per memorizzare le coppie (roadId, Weather)
        List<Pair<String, Weather>> weatherChanges = new ArrayList<>();

        // Ottiene l'array JSON contenente le modifiche al meteo
        JSONArray infoArray = data.getJSONArray("info");

        for (int i = 0; i < infoArray.length(); i++) {
            JSONObject obj = infoArray.getJSONObject(i);
            String roadId = obj.getString("road");
            Weather weather = Weather.valueOf(obj.getString("weather").toUpperCase());

            weatherChanges.add(new Pair<>(roadId, weather));
        }

        return new SetWeatherEvent(time, weatherChanges);
    }

    @Override
    protected void fill_in_data(JSONObject data) {
        JSONArray infoArray = new JSONArray();
        
        JSONObject example = new JSONObject();
        example.put("road", "r1");
        example.put("weather", "SUNNY");
        
        infoArray.put(example);
        
        data.put("time", 1);
        data.put("info", infoArray);
    }
}
