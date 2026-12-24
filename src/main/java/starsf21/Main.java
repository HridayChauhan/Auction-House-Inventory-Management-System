package starsf21;

import java.nio.file.Path;
import javax.swing.SwingUtilities;
import starsf21.io.CsvLoader;
import starsf21.io.LoadResult;
import starsf21.io.ParseError;
import starsf21.io.StatisticsReport;
import starsf21.model.Inventory;
import starsf21.ui.InventoryFrame;

/**
 * Entry point of Stars F21.
 *
 * <p>Three ways to start the program:</p>
 *
 * <pre>
 *   java starsf21.Main                          the interface, with data/inventory.csv
 *   java starsf21.Main data/corrupted_mixed.csv the interface, with another file
 *   java starsf21.Main --console data/inventory.csv   no interface: load, report, print
 * </pre>
 *
 * <p>The console form exists so that a data file can be checked quickly during
 * a demonstration, and so that the corrupted files can be shown without
 * clicking through the interface.</p>
 *
 * <p>The data path is relative to the folder the program is started from, so
 * run it from the project root, which is what IntelliJ does by default. A file
 * that is missing, unreadable, or a folder by mistake does not stop the program:
 * the window opens with an empty inventory and the reason in the status bar.</p>
 */
public final class Main {

    private static final Path DEFAULT_DATA = Path.of("data", "inventory.csv");

    private Main() {
        // entry point only
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--console")) {
            Path file = args.length > 1 ? Path.of(args[1]) : DEFAULT_DATA;
            runConsole(file);
            return;
        }
        Path file = args.length > 0 ? Path.of(args[0]) : DEFAULT_DATA;
        runInterface(file);
    }

    private static void runInterface(Path file) {
        LoadResult result = new CsvLoader().loadSafely(file);

        Inventory inventory = new Inventory();
        result.getItems().forEach(inventory::addItem);

        String status = result.getSummary();
        InventoryFrame.useSystemLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            InventoryFrame frame = new InventoryFrame(
                    inventory, file, result.getErrors(), status);
            frame.setVisible(true);
        });
    }

    private static void runConsole(Path file) {
        LoadResult result = new CsvLoader().loadSafely(file);

        if (result.hasFatalProblem()) {
            System.out.println(result.getSummary());
            return;
        }

        Inventory inventory = new Inventory();
        result.getItems().forEach(inventory::addItem);

        System.out.println(result.getSummary());
        for (ParseError problem : result.getErrors()) {
            System.out.println("  " + problem);
        }
        System.out.println();
        System.out.print(new StatisticsReport().build(inventory));
    }
}
