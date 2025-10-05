package simulator.factories;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.model.DequeuingStrategy;
import simulator.model.Event;
import simulator.model.LightSwitchingStrategy;
import simulator.model.NewJunctionEvent;

public class NewJunctionEventBuilder extends Builder<Event> {
    Factory<LightSwitchingStrategy> lssFactory;
    Factory<DequeuingStrategy> dqsFactory;

    public NewJunctionEventBuilder(Factory<LightSwitchingStrategy> lssFactory, Factory<DequeuingStrategy> dqsFactory) {
    	super("new_junction", "Creates a new junction with specified coordinates and strategies.");
        this.dqsFactory = dqsFactory;
        this.lssFactory = lssFactory;
    }

    @Override
    protected Event create_instance(JSONObject data) {
        if (data == null) return null;
        
        // Estrarre i dati dal JSON
        int time = data.getInt("time");
        String id = data.getString("id");
        
        // Estrarre le coordinate
        JSONArray coor = data.getJSONArray("coor");
        int x = coor.getInt(0);
        int y = coor.getInt(1);
        
        // Estrarre le strategie
        JSONObject lsStrategyData = data.getJSONObject("ls_strategy");
        JSONObject dqStrategyData = data.getJSONObject("dq_strategy");
        
        LightSwitchingStrategy lss = lssFactory.create_instance(lsStrategyData);
        DequeuingStrategy dqs = dqsFactory.create_instance(dqStrategyData);
        
        // Creare e restituire l'istanza di NewJunctionEvent
        return new NewJunctionEvent(time, id, lss,dqs, x, y);
    }
    
    
    @Override
    protected void fill_in_data(JSONObject data) {
        data.put("time", 1);
        data.put("id", "j1");
        
        JSONArray coor = new JSONArray();
        coor.put(100);
        coor.put(200);
        data.put("coor", coor);
        
        // Strategia per il cambio dei semafori (light switching strategy)
        JSONObject lsStrategy = new JSONObject();
        lsStrategy.put("type", "round_robin_lss");
        JSONObject lsData = new JSONObject();
        lsData.put("timeslot", 5);
        lsStrategy.put("data", lsData);
        data.put("ls_strategy", lsStrategy);
        
        // Strategia per la rimozione dei veicoli dalla coda (dequeuing strategy)
        JSONObject dqStrategy = new JSONObject();
        dqStrategy.put("type", "move_first_dqs");
        dqStrategy.put("data", new JSONObject());
        data.put("dq_strategy", dqStrategy);
    }

}
