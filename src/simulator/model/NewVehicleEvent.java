package simulator.model;

import java.util.ArrayList;
import java.util.List;

public class NewVehicleEvent extends Event {
	String id; int maxSpeed; int contClass; List<String> itinerary;

	
	public NewVehicleEvent(int time, String id, int maxSpeed, int contClass, List<String> itinerary) {
		super(time);
		this.id = id;
		this.maxSpeed = maxSpeed;
		this.contClass = contClass;
		this.itinerary = itinerary;
	}

	@Override
	void execute(RoadMap map) {
	    List<Junction> junctionList = new ArrayList<>();

	    for (String j : itinerary) {
	        Junction junction = map.getJunction(j);
	        if (junction == null) {
	            throw new IllegalArgumentException("Junction " + j + " not exist.");
	        }
	        junctionList.add(junction);
	    }

	    Vehicle v = new Vehicle(id, maxSpeed, contClass, junctionList);
	    map.addVehicle(v);
	    v.moveToNextRoad(); 
	}

	@Override
	public String toString() {
	    return String.format("New Vehicle '%s' ",
	                         id);
	}

	

}
