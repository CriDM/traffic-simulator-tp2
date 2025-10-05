package simulator.model;
import java.util.List;
import simulator.misc.Pair;
import simulator.model.Event;
import simulator.model.Road;
import simulator.model.RoadMap;
import simulator.model.Weather;

public class SetWeatherEvent extends Event {
    private List<Pair<String, Weather>> ws;

    public SetWeatherEvent(int time, List<Pair<String, Weather>> ws) {
        super(time);
        if (ws == null) {
            throw new IllegalArgumentException("Weather list cannot be null");
        }
        this.ws = ws;
    }

    @Override
    public void execute(RoadMap map) {
        for (Pair<String, Weather> w : ws) {
            Road road = map.getRoad(w.getFirst());
            if (road == null) {
                throw new IllegalArgumentException("Road with id " + w.getFirst() + " does not exist");
            }
            road.setWeather(w.getSecond());
        }
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Change Weather [");
        for (int i = 0; i < ws.size(); i++) {
            Pair<String, Weather> w = ws.get(i);
            sb.append("(").append(w.getFirst()).append(",").append(w.getSecond()).append(")");
            if (i < ws.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
