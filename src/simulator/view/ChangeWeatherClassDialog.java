package simulator.view;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import simulator.model.SetWeatherEvent;
import simulator.model.Weather;
import simulator.misc.Pair;

public class ChangeWeatherClassDialog extends JDialog {

	private static final long serialVersionUID = 1L;

	private JComboBox<String> _roadBox;
	private JComboBox<Weather> _weatherBox;
	private JSpinner _ticksSpinner;
	List<String> _roadIds;
	int _currentTime;

	private boolean _confirmed;
	private SetWeatherEvent _event;

	public ChangeWeatherClassDialog(Frame parent) {
		super(parent, "Change Weather", true);
		initGUI();
	}

	private void initGUI() {
		setLayout(new BorderLayout());
		setPreferredSize(new Dimension(500, 150));

		JLabel headerLabel = new JLabel("<html>Schedule an event to change the weather of a road</html>",
				JLabel.CENTER);
		headerLabel.setPreferredSize(new Dimension(480, 40));
		add(headerLabel, BorderLayout.NORTH);

		JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

		_roadBox = new JComboBox<>();
		// for (String id : roadIds) _roadBox.addItem(id);
		centerPanel.add(new JLabel("Road:"));
		centerPanel.add(_roadBox);

		_weatherBox = new JComboBox<>(Weather.values());
		centerPanel.add(new JLabel("Weather:"));
		centerPanel.add(_weatherBox);

		_ticksSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
		centerPanel.add(new JLabel("Ticks:"));
		centerPanel.add(_ticksSpinner);

		add(centerPanel, BorderLayout.CENTER);

		JPanel buttonPanel = new JPanel(new FlowLayout());
		JButton okButton = new JButton("OK");
		JButton cancelButton = new JButton("Cancel");

		okButton.addActionListener(e -> {
			_confirmed = true;
			String rid = (String) _roadBox.getSelectedItem();
			Weather w = (Weather) _weatherBox.getSelectedItem();
			int ticks = (int) _ticksSpinner.getValue();
			if(rid!=null && w!=null) _event = new SetWeatherEvent(_currentTime + ticks, List.of(new Pair<>(rid, w)));
			else _event = null;
			setVisible(false);
		});

		cancelButton.addActionListener(e -> {
			_confirmed = false;
			setVisible(false);
		});

		buttonPanel.add(okButton);
		buttonPanel.add(cancelButton);
		add(buttonPanel, BorderLayout.SOUTH);

		setSize(500, 150);
	}

	public boolean isConfirmed() {
		return _confirmed && _event != null;
	}

	public SetWeatherEvent getEvent() {
		return _event;
	}

	public void open(List<String> roadIds, int currentTime) {
		_roadIds = roadIds;
		_roadBox.removeAllItems(); // Rimuovi tutti gli elementi attuali
		for (String id : roadIds) {
			_roadBox.addItem(id); // Aggiungi i nuovi elementi
		}

		// Imposta il valore di currentTime
		_currentTime = currentTime;

		setLocationRelativeTo(getParent());
		this.setVisible(true);
	}
}
