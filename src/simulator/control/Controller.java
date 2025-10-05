package simulator.control;

 import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Objects;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import simulator.model.Event;
import simulator.model.TrafficSimObserver;
import simulator.model.TrafficSimulator;
import simulator.factories.Factory;

public class Controller {
    private TrafficSimulator simulator;
    private Factory<Event> eventsFactory;

    public Controller(TrafficSimulator simulator, Factory<Event> eventsFactory) {
        if (simulator == null || eventsFactory == null) {
            throw new IllegalArgumentException("Simulator and eventsFactory cannot be null.");
        }
        this.simulator = simulator;
        this.eventsFactory = eventsFactory;
    }

    public void loadEvents(InputStream in) {
        Objects.requireNonNull(in, "Input stream cannot be null.");

        JSONObject json = new JSONObject(new JSONTokener(in));
        JSONArray eventsArray = json.getJSONArray("events");

        for (int i = 0; i < eventsArray.length(); i++) {
            JSONObject eventJSON = eventsArray.getJSONObject(i);
            Event e = eventsFactory.create_instance(eventJSON);
            simulator.addEvent(e);
        }
    }

    public void run(int n, OutputStream out) throws FileNotFoundException {
        Objects.requireNonNull(out, "Output stream cannot be null.");
        if (n < 0) {
            throw new IllegalArgumentException("Number of simulation ticks must be non-negative.");
        }

        PrintStream p = new PrintStream(out);
        JSONArray states = new JSONArray();

        for (int i = 0; i < n; i++) {
            simulator.advance();
            states.put(simulator.report());
         }

        JSONObject result = new JSONObject();
        result.put("states", states);
        p.println(result.toString(2));
    }
    
    
    public void run(int n) {
    	for (int i = 0; i < n; i++) {
    		simulator.advance();
    	}
    }


    public void reset() {
        simulator.reset();
    }
    
    
    public void addObserver(TrafficSimObserver o) {
    	simulator.addObserver(o);
    }

    public void removeObserver(TrafficSimObserver o) {
    	simulator.removeObserver(o);
    }
    
    
    public void addEvent(Event e) {
    	simulator.addEvent(e); 
    }


}
