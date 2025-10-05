package simulator.view;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import simulator.control.Controller;
import simulator.model.Event;
import simulator.model.RoadMap;
import simulator.model.TrafficSimObserver;
import simulator.model.Vehicle;
import simulator.model.VehicleStatus;

public class VehiclesTableModel extends AbstractTableModel implements TrafficSimObserver {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private List<Vehicle> _vehicles;
	private String[] _colNames = {"Id", "Location", "Iterinary", "CO2 Class", "Max. Speed", "Speed", "Total CO2", "Distance" };

	public VehiclesTableModel(Controller controller) {
		_vehicles = new ArrayList<>();
		controller.addObserver(this);
	}


	public void reset() {
		_vehicles.clear();
		
		fireTableDataChanged();
	}

	@Override
	public boolean isCellEditable(int row, int column) {
		return false;
	}

	// si no pongo esto no coge el nombre de las columnas
	//
	// this is for the column header
	@Override
	public String getColumnName(int col) {
		return _colNames[col];
	}

	@Override
	// método obligatorio, probad a quitarlo, no compila
	//
	// this is for the number of columns
	public int getColumnCount() {
		return _colNames.length;
	}

	@Override
	// método obligatorio
	//
	// the number of row, like those in the events list
	public int getRowCount() {
		return _vehicles == null ? 0 : _vehicles.size();
	}

	@Override
	// método obligatorio
	// así es como se va a cargar la tabla desde el ArrayList
	// el índice del arrayList es el número de fila pq en este ejemplo
	// quiero enumerarlos.
	//
	// returns the value of a particular cell
	//{"Id", "Location", "Iterinary", "CO2 Class", "Max. Speed", "Speed", "Total CO2", "Distance" };

	public Object getValueAt(int rowIndex, int columnIndex) {
		Object s = null;
		Vehicle v =_vehicles.get(rowIndex);
		switch (columnIndex) {
		case 0:
			s = v.getId();
			break;
		case 1:
			s = v.getStatus() == VehicleStatus.WAITING ? "Waiting:"+v.getItinerary().get(v.getItineraryIndex()):
				v.getStatus() == VehicleStatus.ARRIVED? "Arrived":v.getRoad() + ":"+ v.getLocation();
			break;
		case 2:
			s = v.getItinerary();
			break;
		case 3:
			s = v.getContClass();
			break;
		case 4:
			s = v.getMaxSpeed();
			break;
		case 5:
			s = v.getSpeed();
			break;
		case 6:
			s = v.getTotalCO2();
			break;
		case 7:
			s = v.getTotalDistance();
			break;
		}
		return s;
	}

	@Override
	public void onAdvance(RoadMap map, Collection<Event> events, int time) {
		_vehicles = new ArrayList<>(map.getVehicles());
		fireTableDataChanged();
	}

	@Override
	public void onEventAdded(RoadMap map, Collection<Event> events, Event e, int time) {
		
 	}

	@Override
	public void onReset(RoadMap map, Collection<Event> events, int time) {
		this.reset();
	}

	@Override
	public void onRegister(RoadMap map, Collection<Event> events, int time) {
		_vehicles= new ArrayList<>(map.getVehicles());
		fireTableDataChanged();
		
	}
}
