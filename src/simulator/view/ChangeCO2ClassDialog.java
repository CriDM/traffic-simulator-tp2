package simulator.view;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import simulator.model.SetContClassEvent;
import simulator.misc.Pair;

public class ChangeCO2ClassDialog extends JDialog {

	private static final long serialVersionUID = 1L;

	private JComboBox<String> _vehicleBox;
	private JComboBox<Integer> _co2Box;
	private JSpinner _ticksSpinner;
	private boolean _confirmed;
	private SetContClassEvent _event;
 	private int currentTime;

	public ChangeCO2ClassDialog(Frame parent) {
		super(parent, "Change CO2 Class", true);
		initGUI();
	}

	private void initGUI() {
		setLayout(new BorderLayout());
		setPreferredSize(new Dimension(500, 150));

		JLabel headerLabel = new JLabel("<html>Schedule an event to change the CO2 class of a vehicle</html>",
				JLabel.CENTER);
		headerLabel.setPreferredSize(new Dimension(480, 40));
		add(headerLabel, BorderLayout.NORTH);

		JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

		_vehicleBox = new JComboBox<>();
		centerPanel.add(new JLabel("Vehicle:"));
		centerPanel.add(_vehicleBox);

		_co2Box = new JComboBox<>();
		for (int i = 0; i <= 10; i++)
			_co2Box.addItem(i);
		centerPanel.add(new JLabel("CO2 Class:"));
		centerPanel.add(_co2Box);

		_ticksSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
		centerPanel.add(new JLabel("Ticks:"));
		centerPanel.add(_ticksSpinner);

		add(centerPanel, BorderLayout.CENTER);

		JPanel buttonPanel = new JPanel(new FlowLayout());
		JButton okButton = new JButton("OK");
		JButton cancelButton = new JButton("Cancel");

		okButton.addActionListener(e -> {
			_confirmed = true;
			String vid = (String) _vehicleBox.getSelectedItem();
			int cclass = (int) _co2Box.getSelectedItem();
			int ticks = (int) _ticksSpinner.getValue();
			if (vid != null)
				_event = new SetContClassEvent(currentTime + ticks, List.of(new Pair<>(vid, cclass)));
			else
				_event = null;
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
		setLocationRelativeTo(getParent());
	}

	public void open(List<String> vehicleIds, int currentTime) {
 		_vehicleBox.removeAllItems(); // Rimuovi tutti gli elementi attuali
		for (String id : vehicleIds) {
			_vehicleBox.addItem(id); // Aggiungi i nuovi elementi
		}

 		this.currentTime = currentTime;

		setLocationRelativeTo(getParent());
		this.setVisible(true);
	}

	public boolean isConfirmed() {
		return _confirmed && _event != null;
	}

	public SetContClassEvent getEvent() {
		return _event;
	}
}
