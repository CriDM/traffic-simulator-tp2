package simulator.view;

import java.awt.*;
import java.util.Collection;
import javax.swing.*;

import simulator.control.Controller;
import simulator.model.Event;
import simulator.model.RoadMap;
import simulator.model.TrafficSimObserver;

public class StatusBar extends JPanel implements TrafficSimObserver {

	private static final long serialVersionUID = 1L;

	private JLabel _timeLabel;
	private JLabel _msgLabel;

	public StatusBar(Controller ctrl) {
		initGUI();
		ctrl.addObserver(this);
	}

	private void initGUI() {
		this.setLayout(new FlowLayout(FlowLayout.LEFT));
		this.setBorder(BorderFactory.createBevelBorder(1));

		_timeLabel = new JLabel("Time: 0");
		_msgLabel = new JLabel("Welcome to the Traffic Simulator!");

		this.add(_timeLabel);

		JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
		separator.setPreferredSize(new Dimension(10, 20));
		this.add(separator);

		this.add(_msgLabel);
	}

	@Override
	public void onAdvance(RoadMap map, Collection<Event> events, int time) {
		_timeLabel.setText("Time: " + time);
		_msgLabel.setText("");
	}

	@Override
	public void onEventAdded(RoadMap map, Collection<Event> events, Event e, int time) {
		_msgLabel.setText("Event added: " + e.toString());
	}

	@Override
	public void onReset(RoadMap map, Collection<Event> events, int time) {
		_timeLabel.setText("Time: " + time);
		_msgLabel.setText("Simulation reset.");
	}

	@Override
	public void onRegister(RoadMap map, Collection<Event> events, int time) {
		_timeLabel.setText("Time: " + time);
		_msgLabel.setText("Welcome!");
	}
}
