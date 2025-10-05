package simulator.model;

import java.util.*;

import org.json.JSONArray;
import org.json.JSONObject;

public class RoadMap {

	private List<Junction> junctions;
	private List<Road> roads;
	private List<Vehicle> vehicles;

	private Map<String, Junction> junctionMap;
	private Map<String, Road> roadMap;
	private Map<String, Vehicle> vehicleMap;

	public RoadMap() {
		junctions = new ArrayList<>();
		roads = new ArrayList<>();
		vehicles = new ArrayList<>();
		junctionMap = new HashMap<>();
		roadMap = new HashMap<>();
		vehicleMap = new HashMap<>();
	}

	// Aggiunge un incrocio
	void addJunction(Junction j) {
		if (junctionMap.containsKey(j.getId())) {
			throw new IllegalArgumentException("Junction ID already exists: " + j.getId());
		}
		junctions.add(j);
		junctionMap.put(j.getId(), j);
	}

	// Aggiunge una strada
	void addRoad(Road r) {
		if (roadMap.containsKey(r.getId())) {
			throw new IllegalArgumentException("Road ID already exists: " + r.getId());
		}
		if (!junctionMap.containsKey(r.getSrc().getId()) || !junctionMap.containsKey(r.getDest().getId())) {
			throw new IllegalArgumentException("Source or destination junction not found for road: " + r.getId());
		}
		roads.add(r);
		roadMap.put(r.getId(), r);
	}

	// Aggiunge un veicolo
	void addVehicle(Vehicle v) {
		if (vehicleMap.containsKey(v.getId())) {
			throw new IllegalArgumentException("Vehicle ID already exists: " + v.getId());
		}
		for (int i = 0; i < v.getItinerary().size() - 1; i++) {
			Junction src = v.getItinerary().get(i);
			Junction dest = v.getItinerary().get(i + 1);
			if (src.roadTo(dest) == null) {
				throw new IllegalArgumentException("No road between " + src.getId() + " and " + dest.getId());
			}
		}
		vehicles.add(v);
		vehicleMap.put(v.getId(), v);
	}

 	public Junction getJunction(String id) {
		return junctionMap.get(id);
	}

 	public Road getRoad(String id) {
		return roadMap.get(id);
	}

 	public Vehicle getVehicle(String id) {
		return vehicleMap.get(id);
	}

 	public List<Junction> getJunctions() {
		return Collections.unmodifiableList(junctions);
	}

 	public List<Road> getRoads() {
		return Collections.unmodifiableList(roads);
	}

	
	// TO REMOVE !!!!!!    
	public List<Vehicle> getVehilces() {
		return getVehicles();
	}
	
 	public List<Vehicle> getVehicles() {
		return Collections.unmodifiableList(vehicles);
	}

 	void reset() {
		junctions.clear();
		roads.clear();
		vehicles.clear();
		junctionMap.clear();
		roadMap.clear();
		vehicleMap.clear();
	}

 	public JSONObject report() {
		JSONObject json = new JSONObject();
		JSONArray jArray = new JSONArray();
		JSONArray rArray = new JSONArray();
		JSONArray vArray = new JSONArray();

		for (Junction j : junctions) {
			jArray.put(j.report());
		}
		for (Road r : roads) {
			rArray.put(r.report());
		}
		for (Vehicle v : vehicles) {
			vArray.put(v.report());
		}

		json.put("junctions", jArray);
		json.put("roads", rArray);
		json.put("vehicles", vArray);

		return json;
	}
}
