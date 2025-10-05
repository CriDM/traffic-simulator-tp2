package simulator.factories;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import simulator.model.Event;
import simulator.model.SetContClassEvent;
import simulator.misc.Pair;

public class SetContClassEventBuilder extends Builder<Event> {

    public SetContClassEventBuilder() {
    	super("set_cont_class", "Changes the contamination class of the specified vehicles.");
    }

    @Override
    protected Event create_instance(JSONObject data) {
        int time = data.getInt("time"); // Ottiene il tempo dell'evento

        // Lista per memorizzare le coppie (vehicleId, contaminationClass)
        List<Pair<String, Integer>> contChanges = new ArrayList<>();

        // Ottiene l'array JSON contenente le modifiche alle classi di contaminazione
        JSONArray infoArray = data.getJSONArray("info");

        for (int i = 0; i < infoArray.length(); i++) {
            JSONObject obj = infoArray.getJSONObject(i);
            String vehicleId = obj.getString("vehicle");
            int contClass = obj.getInt("class");

            if (contClass < 0 || contClass > 10) {
                throw new IllegalArgumentException("Contamination class must be between 0 and 10.");
            }

            contChanges.add(new Pair<>(vehicleId, contClass));
        }

        return new SetContClassEvent(time, contChanges);
    }

    @Override
    protected void fill_in_data(JSONObject data) {
        JSONArray infoArray = new JSONArray();
        
        JSONObject example = new JSONObject();
        example.put("vehicle", "v1");
        example.put("class", 3);
        
        infoArray.put(example);
        
        data.put("time", 1);
        data.put("info", infoArray);
    }
}
