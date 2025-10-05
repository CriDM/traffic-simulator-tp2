package simulator.model;

import java.util.*;
import org.json.JSONObject;

public class Junction extends SimulatedObject {
	private List<Road> incomingRoads;
	private Map<Junction, Road> outgoingRoads;
	private List<List<Vehicle>> queues;
	private Map<Road, List<Vehicle>> roadQueueMap;
	private int greenLightIndex;
	private int lastSwitchingTime;
	private LightSwitchingStrategy lsStrategy;
	private DequeuingStrategy dqStrategy;
	private int xCoor;
	private int yCoor;

	Junction(String id, LightSwitchingStrategy lsStrategy, DequeuingStrategy dqStrategy, int xCoor, int yCoor) {
		super(id);

		if (lsStrategy == null || dqStrategy == null)
			throw new IllegalArgumentException("Strategies cannot be null");
		if (xCoor < 0 || yCoor < 0)
			throw new IllegalArgumentException("Coordinates must be non-negative");

		this.lsStrategy = lsStrategy;
		this.dqStrategy = dqStrategy;
		this.setxCoor(xCoor);
		this.setyCoor(yCoor);
		this.incomingRoads = new ArrayList<>();
		this.outgoingRoads = new HashMap<>();
		this.queues = new ArrayList<>();
		this.roadQueueMap = new HashMap<>();
		this.greenLightIndex = -1;
		this.lastSwitchingTime = 0;
	}

	void addIncomingRoad(Road r) {
		if (r.getDest() != this)
			throw new IllegalArgumentException("Road destination does not match this junction");

		incomingRoads.add(r);
		List<Vehicle> queue = new LinkedList<>();
		queues.add(queue);
		roadQueueMap.put(r, queue);
	}

	void addOutgoingRoad(Road r) {
		if (outgoingRoads.containsKey(r.getDest()))
			throw new IllegalArgumentException("An outgoing road to this destination already exists");
		outgoingRoads.put(r.getDest(), r);
	}

	void enter(Vehicle v) {
		Road road = v.getRoad();
		if (!roadQueueMap.containsKey(road))
			throw new IllegalArgumentException("Vehicle is not on an incoming road");
		roadQueueMap.get(road).add(v);
	}

	Road roadTo(Junction j) {
		return outgoingRoads.get(j);
	}

	@Override
	void advance(int time) {
		if (greenLightIndex != -1) {
			List<Vehicle> dequeued = dqStrategy.dequeue(queues.get(greenLightIndex));
			for (Vehicle v : dequeued) {
				v.moveToNextRoad();
				queues.get(greenLightIndex).remove(v);
			}
		}

		int nextGreen = lsStrategy.chooseNextGreen(incomingRoads, queues, greenLightIndex, lastSwitchingTime, time);
		if (nextGreen != greenLightIndex) {
			greenLightIndex = nextGreen;
			lastSwitchingTime = time;
		}
	}
	
	public String getGreenRoad() {
		return greenLightIndex == -1 ? "NONE" : incomingRoads.get(greenLightIndex).getId();
	}

	@Override
	public JSONObject report() {
		JSONObject jo = new JSONObject();
		jo.put("id", _id);
		jo.put("green", this.getGreenRoad());

		List<JSONObject> queueList = new ArrayList<>();
		for (int i = 0; i < incomingRoads.size(); i++) {
			JSONObject queueInfo = new JSONObject();
			queueInfo.put("road", incomingRoads.get(i).getId());
			List<String> vehicleIds = new ArrayList<>();
			for (Vehicle v : queues.get(i)) {
				vehicleIds.add(v.getId());
			}
			queueInfo.put("vehicles", vehicleIds);
			queueList.add(queueInfo);
		}
		jo.put("queues", queueList);

		return jo;
	}

	public int getX() {
		return xCoor;
	}

	public void setxCoor(int xCoor) {
		this.xCoor = xCoor;
	}

	public int getY() {
		return yCoor;
	}

	public void setyCoor(int yCoor) {
		this.yCoor = yCoor;
	}

	public int getGreenLightIndex() {
		return greenLightIndex;
	}
	

	public List<List<Vehicle>> getQueues() {
		return queues;
	}

	public Map<Road, List<Vehicle>> getRoadQueueMap() {
		return roadQueueMap;
	}
	
	public Map<Junction, Road> getOutgoingRoads() {
	    return Collections.unmodifiableMap(outgoingRoads);
	}

	public void setGreenLightIndex(int greenLightIndex) {
		this.greenLightIndex = greenLightIndex;
	}

	public List<Road> getInRoads() {
		return incomingRoads;
	}

	public void setIncomingRoads(List<Road> incomingRoads) {
		this.incomingRoads = incomingRoads;
	}
}
