package simulator.launcher;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import org.apache.commons.cli.*;
import simulator.control.Controller;
import simulator.factories.*;
import simulator.model.*;
import simulator.view.MainWindow;

public class Main {

    private static String _inFile = null;
    private static String _outFile = null;
    private static int _ticks = 10;
    private static String _mode = "gui";
    private static Factory<Event> _eventsFactory = null;

    private static void parseArgs(String[] args) {
        Options cmdLineOptions = buildOptions();
        CommandLineParser parser = new DefaultParser();

        try {
            CommandLine line = parser.parse(cmdLineOptions, args);
            parseHelpOption(line, cmdLineOptions);
            parseModeOption(line);
            parseInFileOption(line);
            parseOutFileOption(line);
            parseTicksOption(line);

            String[] remaining = line.getArgs();
            if (remaining.length > 0) {
                throw new ParseException("Unexpected arguments: " + String.join(" ", remaining));
            }
        } catch (ParseException e) {
            System.err.println("Error parsing arguments: " + e.getMessage());
            System.exit(1);
        }
    }

    private static Options buildOptions() {
        Options cmdLineOptions = new Options();
        cmdLineOptions.addOption(Option.builder("i").longOpt("input").hasArg().desc("Events input file").build());
        cmdLineOptions.addOption(Option.builder("o").longOpt("output").hasArg().desc("Output file for reports.").build());
        cmdLineOptions.addOption(Option.builder("t").longOpt("ticks").hasArg().desc("Simulation ticks (default: 10).").build());
        cmdLineOptions.addOption(Option.builder("m").longOpt("mode").hasArg().desc("Execution mode: 'gui' (default) or 'console'").build());
        cmdLineOptions.addOption(Option.builder("h").longOpt("help").desc("Print this message").build());
        return cmdLineOptions;
    }

    private static void parseHelpOption(CommandLine line, Options cmdLineOptions) {
        if (line.hasOption("h")) {
            HelpFormatter formatter = new HelpFormatter();
            formatter.printHelp(Main.class.getCanonicalName(), cmdLineOptions, true);
            System.exit(0);
        }
    }

    private static void parseModeOption(CommandLine line) {
        String mode = line.getOptionValue("m");
        if (mode != null && (mode.equals("gui") || mode.equals("console"))) {
            _mode = mode;
        } else if (mode != null) {
            System.err.println("Invalid mode: " + mode);
            System.exit(1);
        }
    }

    private static void parseInFileOption(CommandLine line) throws ParseException {
        _inFile = line.getOptionValue("i");
        if (_mode.equals("console") && _inFile == null) {
            throw new ParseException("An events input file is required in console mode.");
        }
    }

    private static void parseOutFileOption(CommandLine line) {
        _outFile = line.getOptionValue("o");
    }

    private static void parseTicksOption(CommandLine line) throws ParseException {
        String ticksStr = line.getOptionValue("t");
        if (ticksStr != null) {
            try {
                _ticks = Integer.parseInt(ticksStr);
                if (_ticks < 0) {
                    throw new ParseException("Number of ticks must be non-negative.");
                }
            } catch (NumberFormatException e) {
                throw new ParseException("Invalid number of ticks: " + ticksStr);
            }
        }
    }

    private static void initFactories() {
        Factory<LightSwitchingStrategy> lssFactory = new BuilderBasedFactory<>(
            List.of(new RoundRobinStrategyBuilder(), new MostCrowdedStrategyBuilder()));

        Factory<DequeuingStrategy> dqsFactory = new BuilderBasedFactory<>(
            List.of(new MoveFirstStrategyBuilder(), new MoveAllStrategyBuilder()));

        List<Builder<Event>> eventBuilders = new ArrayList<>();
        eventBuilders.add(new NewJunctionEventBuilder(lssFactory, dqsFactory));
        eventBuilders.add(new NewCityRoadEventBuilder());
        eventBuilders.add(new NewInterCityRoadEventBuilder());
        eventBuilders.add(new NewVehicleEventBuilder());
        eventBuilders.add(new SetWeatherEventBuilder());
        eventBuilders.add(new SetContClassEventBuilder());

        _eventsFactory = new BuilderBasedFactory<>(eventBuilders);
    }

    private static void startBatchMode() {
        TrafficSimulator simulator = new TrafficSimulator();
        Controller controller = new Controller(simulator, _eventsFactory);

        try (InputStream in = new FileInputStream(_inFile);
             OutputStream out = (_outFile == null) ? System.out : new FileOutputStream(_outFile)) {
            
            controller.loadEvents(in);
            controller.run(_ticks, out);
            
            System.out.println("Simulation completed successfully.");
        } catch (IOException e) {
            System.err.println("Error processing files: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void startGUIMode() {
        TrafficSimulator simulator = new TrafficSimulator();
        Controller controller = new Controller(simulator, _eventsFactory);

        if (_inFile != null) {
            try (InputStream in = new FileInputStream(_inFile)) {
                controller.loadEvents(in);
            } catch (IOException e) {
                System.err.println("Error loading events file: " + e.getMessage());
                System.exit(1);
            }
        }

        SwingUtilities.invokeLater(() -> new MainWindow(controller));
    }

    private static void start(String[] args) {
        try {
            initFactories();
            parseArgs(args);
            if (_mode.equals("console")) {
                startBatchMode();
            } else {
                startGUIMode();
            }
        } catch (Exception e) {
            System.err.println("Critical error: " + e.getMessage());
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        start(args);
    }
}

// se non c'è dialog lo creo -> faccio dialog open lista, view utilities getpanel 
// open -> setLocali
// se stanno in waiting in localitation vehicles e la junction
// control panel -> add jtoolbar invece di leftpanel ecc 
// id strada un vehicles 
// usa : invece di = in junction -> queues 

