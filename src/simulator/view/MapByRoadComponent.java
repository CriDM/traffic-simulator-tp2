package simulator.view;

import simulator.control.Controller;
import simulator.model.*;
import simulator.model.Event;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Collection;

import javax.imageio.ImageIO;

public class MapByRoadComponent extends JComponent implements TrafficSimObserver {

	private static final long serialVersionUID = 1L;

	private static final int ROAD_Y_GAP = 50;
	private static final int ROAD_MARGIN = 50;

	private RoadMap _map;
	private Image _carImg, _cloudImg, _rainImg, _stormImg, _sunImg, _windImg;
	private Image[] _contImgs = new Image[6];

	public MapByRoadComponent(Controller ctrl) {
		setPreferredSize(new Dimension(300, 200));
		initGUI();
		ctrl.addObserver(this);
	}

	private void initGUI() {
		try {
			_carImg = ImageIO.read(new File("resources/icons/car.png"));
			_cloudImg = ImageIO.read(new File("resources/icons/cloud.png"));
			_rainImg = ImageIO.read(new File("resources/icons/rain.png"));
			_stormImg = ImageIO.read(new File("resources/icons/storm.png"));
			_sunImg = ImageIO.read(new File("resources/icons/sun.png"));
			_windImg = ImageIO.read(new File("resources/icons/wind.png"));
			for (int i = 0; i <= 5; i++) {
				_contImgs[i] = ImageIO.read(new File("resources/icons/cont_" + i + ".png"));
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@Override
	protected void paintComponent(Graphics graphics) {
		super.paintComponent(graphics);
		Graphics2D g = (Graphics2D) graphics;
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		
		// clear with a background color

		g.setColor(Color.WHITE);
		g.clearRect(0, 0, getWidth(), getHeight());
		g.fillRect(0, 0, getWidth(), getHeight());

		if (_map == null || _map.getJunctions().size() == 0 ) {
			g.setColor(Color.RED);
			g.drawString("No map yet!", getWidth() / 2 - 50, getHeight() / 2);
			return;
		}

		int i = 0;
		for (Road r : _map.getRoads()) {
			int y = (i + 1) * ROAD_Y_GAP;
			int x1 = ROAD_MARGIN;
			int x2 = getWidth() - 100;

			// draw road line
			g.setColor(Color.BLACK);
			g.drawLine(x1, y, x2, y);

			// draw junctions
			g.setColor(Color.BLUE);
			g.fillOval(x1 - 5, y - 5, 10, 10);
			int greenIndex = r.getDest().getGreenLightIndex();
			if (greenIndex != -1 && r.equals(r.getDest().getInRoads().get(greenIndex))) {
				g.setColor(Color.GREEN);
			} else {
				g.setColor(Color.RED);
			}
			g.fillOval(x2 - 5, y - 5, 10, 10);

			// draw road ID
			g.setColor(Color.BLACK);
			g.drawString(r.getId(), 10, y);

			// draw vehicles
			for (Vehicle v : _map.getVehicles()) {
				if (v.getRoad() == r && v.getStatus() != VehicleStatus.ARRIVED) {
					int x = x1 + (int) ((x2 - x1) * ((double) v.getLocation() / (double) r.getLength()));
					g.drawImage(_carImg, x, y - 16, 16, 16, this);
					
					int vLabelColor = (int) (25.0 * (10.0 - (double) v.getContClass()));
					g.setColor(new Color(0, vLabelColor, 0));
					g.drawString(v.getId(), x, y - 18);
				}
			}

			// draw weather icon
			Image weatherIcon = switch (r.getWeather()) {
				case CLOUDY -> _cloudImg;
				case RAINY -> _rainImg;
				case STORM -> _stormImg;
				case SUNNY -> _sunImg;
				case WINDY -> _windImg;
			};
			g.drawImage(weatherIcon, getWidth() - 80, y - 16, 32, 32, this);

			// draw contamination icon
			double A = r.getTotalCO2();
			double B = r.getContLimit();
			int C = (int) Math.floor(Math.min(A / (1.0 + B), 1.0) / 0.19);
			C = Math.min(C, 5);
			g.drawImage(_contImgs[C], getWidth() - 40, y - 16, 32, 32, this);

			i++;
		}
	}

	private void update(RoadMap map) {
		SwingUtilities.invokeLater(() -> {
			_map = map;
			repaint();
		});
	}

	@Override
	public void onAdvance(RoadMap map, Collection<Event> events, int time) {
		update(map);
	}

	@Override
	public void onEventAdded(RoadMap map, Collection<Event> events, Event e, int time) {
		update(map);
	}

	@Override
	public void onReset(RoadMap map, Collection<Event> events, int time) {
		update(map);
	}

	@Override
	public void onRegister(RoadMap map, Collection<Event> events, int time) {
		update(map);
	}
}
