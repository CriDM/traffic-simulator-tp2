package simulator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONObject;

public class Vehicle extends SimulatedObject {
    private List<Junction> itinerary;
    private int maxSpeed;
    private int currentSpeed;
    private VehicleStatus status;
    private Road road;
    private int location;
    private int contClass;
    private int totalCO2;
    private int totalDistance;
    private int itineraryIndex;

    Vehicle(String id, int maxSpeed, int contClass, List<Junction> itinerary) {
        super(id);
        if (id == null || id.isEmpty())
            throw new IllegalArgumentException("ID cannot be empty");
        if (maxSpeed <= 0)
            throw new IllegalArgumentException("Maximum speed must be positive");
        if (contClass < 0 || contClass > 10)
            throw new IllegalArgumentException("Contamination class must be between 0 and 10");
        if (itinerary == null || itinerary.size() < 2)
            throw new IllegalArgumentException("Itinerary must have at least two junctions");

        this.itinerary = Collections.unmodifiableList(new ArrayList<>(itinerary));
        this.maxSpeed = maxSpeed;
        this.currentSpeed = 0;
        this.status = VehicleStatus.PENDING;
        this.road = null;
        this.location = 0;
        this.contClass = contClass;
        this.totalCO2 = 0;
        this.totalDistance = 0;
        this.itineraryIndex = 0;
    }

    void setSpeed(int s) {
        if (s < 0)
            throw new IllegalArgumentException("Speed cannot be negative");
        if (status == VehicleStatus.TRAVELING)
            this.currentSpeed = Math.min(s, this.maxSpeed);
    }

    void setContaminationClass(int c) {
        if (c < 0 || c > 10)
            throw new IllegalArgumentException("Contamination class must be between 0 and 10");
        this.contClass = c;
    }

    void advance(int time) {
        if (this.status != VehicleStatus.TRAVELING)
            return;

        int newLocation = Math.min(this.location + this.currentSpeed, this.road.getLength());
        int distanceTraveled = newLocation - this.location;

        this.totalDistance += distanceTraveled;
        this.location = newLocation;

        int emittedCO2 = distanceTraveled * this.contClass;
        this.totalCO2 += emittedCO2;
        this.road.addContamination(emittedCO2);

        if (this.location == this.road.getLength()) {
            this.status = VehicleStatus.WAITING;
            this.currentSpeed = 0;
            this.road.getDest().enter(this);
        }
    }

    void moveToNextRoad() {
        if (this.status != VehicleStatus.PENDING && this.status != VehicleStatus.WAITING)
            throw new IllegalStateException("Vehicle can only move to the next road if it's Pending or Waiting");

        if (this.status == VehicleStatus.WAITING && this.road != null)
            this.road.exit(this);

        if (this.itineraryIndex == this.itinerary.size() - 1) {
            this.status = VehicleStatus.ARRIVED;
            this.road = null;
            this.location = 0;
            return;
        }

        Junction currentJunction = this.itinerary.get(this.itineraryIndex);
        this.itineraryIndex++;
        Junction nextJunction = this.itinerary.get(this.itineraryIndex);

        this.road = currentJunction.roadTo(nextJunction);
        this.location = 0;
        this.road.enter(this);
        this.status = VehicleStatus.TRAVELING;
    }

    public JSONObject report() {
        JSONObject json = new JSONObject();
        json.put("id", getId());
        json.put("speed", currentSpeed);
        json.put("distance", totalDistance);
        json.put("co2", totalCO2);
        json.put("class", contClass);
        json.put("status", status.toString());

        if (road != null) {
            json.put("road", road.getId());
            json.put("location", location);
        }

        return json;
    }

	// Getters
	public int getLocation() {
		return location;
	}

	public int getSpeed() {
		return currentSpeed;
	}

	public int getMaxSpeed() {
		return maxSpeed;
	}

	public int getContClass() {
		return contClass;
	}

	public VehicleStatus getStatus() {
		return status;
	}

	public int getTotalCO2() {
		return totalCO2;
	}

	public List<Junction> getItinerary() {
		return itinerary;
	}

	public Road getRoad() {
		return road;
	}

	public int getCurrentSpeed() {
		return currentSpeed;
	}

	public int getTotalDistance() {
		return totalDistance;
	}

	public int getItineraryIndex() {
		return itineraryIndex;
	}

	public void setItinerary(List<Junction> itinerary) {
		if (itinerary == null || itinerary.size() < 2)
			throw new IllegalArgumentException("Itinerary must have at least two junctions");
		this.itinerary = Collections.unmodifiableList(new ArrayList<>(itinerary));;
	}

	public void setMaxSpeed(int maxSpeed) {
		if (maxSpeed <= 0)
			throw new IllegalArgumentException("Maximum speed must be positive");
		this.maxSpeed = maxSpeed;
	}

	public void setCurrentSpeed(int currentSpeed) {
		this.currentSpeed = currentSpeed;
	}

	public void setStatus(VehicleStatus status) {
		this.status = status;
	}

	public void setRoad(Road road) {
		this.road = road;
	}

	public void setLocation(int location) {
		this.location = location;
	}

	public void setContClass(int contClass) {
		if (contClass < 0 || contClass > 10)
			throw new IllegalArgumentException("Contamination class must be between 0 and 10");
		this.contClass = contClass;
	}

	public void setTotalCO2(int totalCO2) {
		this.totalCO2 = totalCO2;
	}

	public void setTotalDistance(int totalDistance) {
		this.totalDistance = totalDistance;
	}

	public void setItineraryIndex(int itineraryIndex) {
		this.itineraryIndex = itineraryIndex;
	}
	
	
	
}
