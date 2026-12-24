package starsf21.ui;

import java.awt.Dimension;
import java.nio.file.Path;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.UIManager;
import starsf21.io.ParseError;
import starsf21.model.Inventory;

/**
 * The application window.
 *
 * <p>All of the interface lives in {@link InventoryPanel}; this class only adds
 * the window around it. Keeping the two apart is what allows the panel to be
 * painted into an image without a display, which is how the screenshots in the
 * report were made.</p>
 */
public class InventoryFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public InventoryFrame(Inventory inventory, Path dataFile,
                          List<ParseError> problems, String status) {
        super("Stars F21 - Inventory Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new InventoryPanel(inventory, dataFile, problems, status));
        setSize(1200, 640);
        setMinimumSize(new Dimension(960, 520));
        setLocationRelativeTo(null);
    }

    /** Uses the platform look and feel where one is available. */
    public static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // the default look and feel is an acceptable fallback
        }
    }
}
