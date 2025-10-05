package simulator.model;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

import org.json.JSONObject;


public class TrafficSimulator implements Observable<TrafficSimObserver>{

	private RoadMap roadMap;
	private Queue<Event> events;
	private int time;
    private List<TrafficSimObserver> observers;


	public TrafficSimulator() {
		time = 0;
		events = new PriorityQueue<Event>();
		roadMap = new RoadMap();
		observers = new ArrayList<>();
	}
	

	public void addEvent(Event e) {
		events.add(e);
		for (TrafficSimObserver o : observers) {
			o.onEventAdded(roadMap, events, e, time);
		}
	}

	public void advance() { 
		++time;

		while (!events.isEmpty() && events.peek().getTime() == time) {
			events.poll().execute(roadMap);
		}
		
		for (Junction junction : roadMap.getJunctions()) {
			junction.advance(time);
		}

		for (Road road : roadMap.getRoads()) {
			road.advance(time);
		}
	
		for (TrafficSimObserver o : observers) {
			o.onAdvance(roadMap, events, time);
		}

	}

	public void reset() {
		roadMap.reset();
		events.clear();
		time = 0;
		
		for (TrafficSimObserver o : observers) {
			o.onReset(roadMap, events, time);
		}
	}

	public JSONObject report() {
		JSONObject json = new JSONObject();
		json.put("time", time);
		json.put("state", roadMap.report());
		return json;
	}

	
	
	@Override
	public void addObserver(TrafficSimObserver o) {
		 observers.add(o);
		 o.onRegister(roadMap, events, time);
	}

	@Override
	public void removeObserver(TrafficSimObserver o) {
		 observers.remove(o);
		
	}

}
