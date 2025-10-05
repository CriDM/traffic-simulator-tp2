package simulator.model;

import java.util.*;

import org.json.JSONArray;
import org.json.JSONObject;

public abstract class Road extends SimulatedObject {
	protected Junction source;
	protected Junction destination;
	protected int length;
	protected int maxSpeed;
	protected int speedLimit;
	protected int contaminationLimit;
	protected Weather weather;
	protected int totalContamination;
	protected List<Vehicle> vehicles;

	Road(String id, Junction srcJunc, Junction destJunc, int maxSpeed, int contLimit, int length, Weather weather) {
		super(id);
		if (maxSpeed <= 0 || contLimit < 0 || length <= 0 || srcJunc == null || destJunc == null || weather == null) {
			throw new IllegalArgumentException("Invalid road parameters");
		}
		this.source = srcJunc;
		this.destination = destJunc;
		this.length = length;
		this.maxSpeed = maxSpeed;
		this.speedLimit = maxSpeed;
		this.contaminationLimit = contLimit;
		this.weather = weather;
		this.totalContamination = 0;
		this.vehicles = new ArrayList<>();
		srcJunc.addOutgoingRoad(this);
		destJunc.addIncomingRoad(this);
	}

	void enter(Vehicle v) {
 		if (v.getLocation() != 0 || v.getSpeed() != 0) {
			throw new IllegalArgumentException("Vehicle must enter the road at position 0 with speed 0");
		}
		
		vehicles.add(v);
	 
	}

	void exit(Vehicle v) {
		vehicles.remove(v);
	}

	void setWeather(Weather w) {
		if (w == null) {
			throw new IllegalArgumentException("Weather cannot be null");
		}
		this.weather = w;
	}

	void addContamination(int c) {
		if (c < 0) {
			throw new IllegalArgumentException("Contamination value cannot be negative");
		}
		this.totalContamination += c;
	}

	abstract void reduceTotalContamination();

	abstract void updateSpeedLimit();

	abstract int calculateVehicleSpeed(Vehicle v);

	void advance(int time) {
		reduceTotalContamination();
		updateSpeedLimit();
		
		for (Vehicle v : vehicles) {
			v.setSpeed(calculateVehicleSpeed(v)); 
			v.advance(time);  
		}

		vehicles.sort(new ComparatorVehicleByLocInv());
		//vehicles.sort(Comparator.comparing(Vehicle::getLocation).reversed()); 

	}

	public JSONObject report() {
		JSONObject jo = new JSONObject();
		jo.put("id", _id);
		jo.put("speedlimit", speedLimit);
		jo.put("weather", weather.toString());
		jo.put("co2", totalContamination);
		JSONArray vehicleIds = new JSONArray();
		for (Vehicle v : vehicles) {
			vehicleIds.put(v.getId());
		}
		jo.put("vehicles", vehicleIds);
		return jo;
	}

	public int getLength() {
		return length;
	}

	public Junction getSrc() {
		return source;
	}

	public Junction getDest() {
		return destination;
	}

	public Weather getWeather() {
		return weather;
	}

	public int getContLimit() {
		return contaminationLimit;
	}

	public int getMaxSpeed() {
		return maxSpeed;
	}

	public int getTotalCO2() {
		return totalContamination;
	}

	public int getSpeedLimit() {
		return speedLimit;
	}

	public List<Vehicle> getVehicles() {
		return Collections.unmodifiableList(vehicles);
	}
}