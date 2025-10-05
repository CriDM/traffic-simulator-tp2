## Traffic Simulator — TP2 (Tecnología de la programación 2, UCM)

This repository contains a traffic simulator implemented as a course project for "TP2 — Tecnología de la programación 2" at Universidad Complutense de Madrid (UCM).

The simulator models roads, junctions, vehicles and events, and it includes both a GUI front-end and a console (batch) mode. The main launcher is `simulator.launcher.Main`.

## Screenshot

Below is a screenshot of the graphical application (GUI):

![Traffic Simulator screenshot](resources/screenshot-full.png)

## Features

- Event-driven traffic simulation (new vehicles, new roads, weather changes, CO₂ changes, etc.)
- Pluggable factories and builders for strategies and events
- Two execution modes: graphical user interface (default) and console (batch) mode

## Project structure (important folders)

- `src/` — Java source code (core simulation, factories, view, launcher)
  - `simulator/launcher/Main.java` — main entry point
  - `simulator/control/Controller.java` — controller that connects model and view / batch runner
  - `simulator/model/` — domain model (Vehicle, Road, Junction, Event, TrafficSimulator, ...)
  - `simulator/factories/` — builders and factories for events and strategies
  - `simulator/view/` — Swing GUI components (MainWindow, panels, dialogs)
- `resources/examples/` — example input JSON files and expected outputs you can use to test the simulator

## Requirements

- Java JDK 8 or later installed (OpenJDK or Oracle JDK)
- Apache Commons CLI (used for parsing command-line options). If you use Maven or Gradle, add `commons-cli` as a dependency. Otherwise you can download the JAR manually.

Recommended: use JDK 11 or newer, and an IDE (IntelliJ IDEA / Eclipse) for easier import and running.

## Quick start - Using an IDE (recommended)

- Import the project as a plain Java project (or create a new project and add `src` as source root).
- Add `commons-cli` to the project's classpath (via Maven/Gradle or by adding the downloaded JAR in `lib/`).
- Set the main class to `simulator.launcher.Main` and run with desired program arguments.

### Using Eclipse

If you developed the project with Eclipse (or want to open it there), follow these steps:

1. Import the project

- File → Import → General → Existing Projects into Workspace and select the project root folder, or
- File → New → Java Project and set the `src/` folder as the project's source folder.

2. Add the Commons CLI library

- Download `commons-cli-1.4.jar` into a `lib/` folder inside the project (or keep it elsewhere).
- Right-click the project → Properties → Java Build Path → Libraries → Add JARs (if the JAR is inside the project) or Add External JARs.
- Ensure the JAR appears under the project's classpath and is exported if necessary (Order and Export tab).

3. Configure a run configuration

- Run → Run Configurations… → Java Application → New configuration.
- Main class: `simulator.launcher.Main` (use Search… if needed).
- Arguments tab: add program arguments such as `-i resources/examples/ex1.json` or `-m console -i resources/examples/ex1.json -t 50 -o results/output.json`.
- (Optional) Set the Working directory to the project root so relative resource paths resolve correctly.

4. Run

- Run the configuration. For GUI mode run without `-m console`; for batch runs use `-m console` and provide `-i` input.

Notes for Eclipse users

- If Eclipse complains about module settings (Java 9+), you can run the project on the classpath (not module path) by placing external JARs on the classpath and using the default launcher settings.


## Examples

- Example input files are under `resources/examples/` (`ex1.json`, `ex2.json`, ...). Use them with the `-i` option for batch runs or to preload events in GUI mode.

## Notes about the codebase

- Main entry point: `simulator.launcher.Main` — it creates the factories, parses options and starts either GUI or batch execution.
- The simulation core is in `simulator/model/` and `simulator/control/Controller.java` executes the simulation loop when running in batch mode.
- The GUI uses Swing and the main window class is `simulator.view.MainWindow`.

## License 

This project was developed as an academic assignment for TP2 (Tecnología de la programación 2) at UCM.
