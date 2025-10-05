package simulator.view;

import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.*;

import simulator.control.Controller;
import simulator.model.*;
import simulator.model.Event;

public class ControlPanel extends JToolBar implements TrafficSimObserver {

	private static final long serialVersionUID = 1L;

	private JFileChooser _fileChooser;
	private JButton _openButton;
	private JButton _co2Button;
	private JButton _weatherButton;
	private JButton _playButton;
	private JButton _pauseButton;
	private JButton _exitButton;

	
	private JLabel _ticksLabel;
	private JSpinner _ticksSpinner;

	private boolean _stopped = true;
	private Controller _ctrl;

	// Liste aggiornate tramite observer
	private List<String> _vehicleIds = new ArrayList<>();
	private List<String> _roadIds = new ArrayList<>();
	private int _currentTime = 0;
	
	private ChangeWeatherClassDialog weatherDialog;
	private ChangeCO2ClassDialog co2Dialog;

	public ControlPanel(Controller ctrl) {
		_ctrl = ctrl;
		_ctrl.addObserver(this);
		initGUI();
	}

	private void initGUI() {
		this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
		


		_fileChooser = new JFileChooser();
		_fileChooser.setCurrentDirectory(new File("resources/examples"));

		// --- OPEN FILE ---
		_openButton = new JButton(new ImageIcon("resources/icons/open.png"));
		_openButton.setToolTipText("Load events file");
		_openButton.addActionListener(e -> {
			if (_fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
				try {
					_ctrl.reset();
					_ctrl.loadEvents(new FileInputStream(_fileChooser.getSelectedFile()));
				} catch (FileNotFoundException ex) {
					showError("File not found");
				} catch (Exception ex) {
					showError("Error loading file: " + ex.getMessage());
				}
			}
		});

		// --- CHANGE CO2 ---
		_co2Button = new JButton(new ImageIcon("resources/icons/co2class.png"));
		_co2Button.setToolTipText("Change CO2 class");
		_co2Button.addActionListener(e -> {
			if(co2Dialog == null) {
				 co2Dialog = new ChangeCO2ClassDialog(
						 ViewUtils.getWindow(this));
							
			}
			co2Dialog.open(_vehicleIds, _currentTime);
			if (co2Dialog.isConfirmed())
				_ctrl.addEvent(co2Dialog.getEvent());
		});

		// --- CHANGE WEATHER ---
		_weatherButton = new JButton(new ImageIcon("resources/icons/weather.png"));
		_weatherButton.setToolTipText("Change weather");
		
		_weatherButton.addActionListener(e -> {
			if(weatherDialog == null) {
				weatherDialog = new ChangeWeatherClassDialog(
						ViewUtils.getWindow(this));
						 
			}
			weatherDialog.open(_roadIds, _currentTime);
			
			if (weatherDialog.isConfirmed())
				_ctrl.addEvent(weatherDialog.getEvent());
		});

		// --- RUN ---
		_playButton = new JButton(new ImageIcon("resources/icons/run.png"));
		_playButton.setToolTipText("Run the simulator");
		_playButton.addActionListener(e -> {
			_stopped = false;
			enableToolBar(false);
			run_sim((int) _ticksSpinner.getValue());
		});

		// --- PAUSE ---
		_pauseButton = new JButton(new ImageIcon("resources/icons/stop.png"));
		_pauseButton.setToolTipText("Stop the simulator");
		_pauseButton.addActionListener(e -> {
			_stopped = true;
		});

		// --- TICKS SPINNER ---
		
		_ticksLabel = new JLabel("Ticks: ");
		_ticksSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 10000, 1));
		_ticksSpinner.setMaximumSize(new Dimension(60, 25)); // Impedisce allargamento


		// --- EXIT BUTTON ---
		_exitButton = new JButton(new ImageIcon("resources/icons/exit.png"));
		_exitButton.setToolTipText("Exit the simulator");
		_exitButton.addActionListener(e -> {
			int option = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Exit Confirmation",
					JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
			if (option == JOptionPane.YES_OPTION) {
				System.exit(0);
			}
		});		
		
		this.add(_openButton);
		this.addSeparator();
		this.add(_co2Button);
		this.add(_weatherButton);
		this.addSeparator();
		this.add(_playButton);
		this.add(_pauseButton);
		this.add(_ticksLabel);
		this.add(_ticksSpinner);
		this.add(Box.createHorizontalGlue()); // Spinge a destra ciò che segue
		this.addSeparator();
		this.add(_exitButton);
	}

	// --- RUN SIMULATION IN LOOP ---
	private void run_sim(int n) {
		if (n > 0 && !_stopped) {
			try {
				_ctrl.run(1);
				//SwingUtilities.invokeLater(() -> run_sim(n - 1));
				new javax.swing.Timer(100, e -> {
					((javax.swing.Timer) e.getSource()).stop();
					run_sim(n - 1);
				}).start();
			} catch (Exception e) {
				showError("Error during simulation: " + e.getMessage());
				_stopped = true;
				enableToolBar(true);
			}
		} else {
			_stopped = true;
			enableToolBar(true);
		}
	}

	private void enableToolBar(boolean b) {
		_openButton.setEnabled(b);
		_co2Button.setEnabled(b);
		_weatherButton.setEnabled(b);
		_playButton.setEnabled(b);
		_ticksSpinner.setEnabled(b);
	}

	private void showError(String msg) {
		JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
	}

	// === OBSERVER METODI ===

	@Override
	public void onAdvance(RoadMap map, Collection<Event> events, int time) {
		updateData(map, time);
	}

	@Override
	public void onEventAdded(RoadMap map, Collection<Event> events, Event e, int time) {
		updateData(map, time);
	}

	@Override
	public void onReset(RoadMap map, Collection<Event> events, int time) {
		updateData(map, time);
	}

	@Override
	public void onRegister(RoadMap map, Collection<Event> events, int time) {
		updateData(map, time);
	}

	private void updateData(RoadMap map, int time) {
		_currentTime = time;

		_vehicleIds.clear();
		for (Vehicle v : map.getVehicles())
			_vehicleIds.add(v.getId());

		_roadIds.clear();
		for (Road r : map.getRoads())
			_roadIds.add(r.getId());
	}

}
