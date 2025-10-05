package simulator.model;
import java.util.List;

import simulator.misc.Pair;


public class SetContClassEvent extends Event {

	List<Pair<String,Integer>> cs;
	
	public SetContClassEvent(int time, List<Pair<String,Integer>> cs)  {
		  super(time);
		  if (cs == null) {
	            throw new IllegalArgumentException("Contamination class list cannot be null");
	        }
		  this.cs=cs;
 		}
	
	@Override
	void execute(RoadMap map) {
		for(Pair<String,Integer> c: cs) {
			Vehicle vehicle = map.getVehicle(c.getFirst());
			 if (vehicle == null) {
	                throw new IllegalArgumentException("Vehicle with id " + c.getFirst() + " does not exist");
	            }
			 vehicle.setContaminationClass(c.getSecond());
		}
	}
	
	
	public String toString() {
	    StringBuilder sb = new StringBuilder("Change CO2 class [");
	    for (int i = 0; i < cs.size(); i++) {
	        Pair<String, Integer> w = cs.get(i);
	        sb.append("(").append(w.getFirst()).append(",").append(w.getSecond()).append(")");
	        if (i < cs.size() - 1) {
	            sb.append(", ");
	        }
	    }
	    sb.append("]");
	    return sb.toString();
	}

}
