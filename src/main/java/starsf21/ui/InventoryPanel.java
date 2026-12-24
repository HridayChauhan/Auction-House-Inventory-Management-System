package starsf21.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import starsf21.io.CsvSaver;
import starsf21.io.ParseError;
import starsf21.io.StatisticsReport;
import starsf21.model.Collectible;
import starsf21.model.Condition;
import starsf21.model.Inventory;

/**
 * The whole prototype interface: the item list and the buttons that act on it.
 *
 * <p>It is a panel rather than a window so that it can be laid out and painted
 * without a display, which is how the screenshots in the report were produced.
 * {@link InventoryFrame} is the thin window that holds it.</p>
 *
 * <p>The panel holds no business logic. Every question about the collection is
 * asked of {@link Inventory}, every file is read or written by the io package,
 * and every change to an item goes through the setters on
 * {@link Collectible}. What is left here is wiring and layout.</p>
 */
public class InventoryPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    private static final Font SUBTITLE_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    private static final Font MONO_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 12);
    private static final Color HEADER_BACKGROUND = new Color(0x1F3B57);
    private static final Color HEADER_TEXT = new Color(0xF2F6FA);
    private static final Color STRIPE = new Color(0xF4F7FA);

    private final transient Inventory inventory;
    private final CollectibleTableModel tableModel = new CollectibleTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton problemsButton = new JButton("Problems (0)");

    private transient List<ParseError> problems;
    private transient Path dataFile;

    /**
     * @param inventory the items to show
     * @param dataFile  the file they came from, used as the default for saving
     * @param problems  the records that could not be read, if any
     * @param status    the message shown in the status bar
     */
    public InventoryPanel(Inventory inventory, Path dataFile,
                          List<ParseError> problems, String status) {
        this.inventory = inventory;
        this.dataFile = dataFile;
        this.problems = List.copyOf(problems);
        this.tableModel.setItems(inventory.getItems());

        setLayout(new BorderLayout(0, 0));
        setBackground(Color.WHITE);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);

        setStatus(status);
        problemsButton.setText("Problems (" + this.problems.size() + ")");
        problemsButton.setEnabled(!this.problems.isEmpty());
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    private JComponent buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(HEADER_BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Stars F21  -  Inventory Manager");
        title.setFont(TITLE_FONT);
        title.setForeground(HEADER_TEXT);

        JLabel subtitle = new JLabel(
                "OCP auction house  |  memorabilia, vinyl records, toys and sculptures  |  "
                        + "stage 4 prototype");
        subtitle.setFont(SUBTITLE_FONT);
        subtitle.setForeground(new Color(0xC6D6E4));

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    private JComponent buildTable() {
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xE2E8EE));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        table.setSelectionBackground(new Color(0xD6E6F5));
        table.setSelectionForeground(Color.BLACK);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        table.getColumnModel().getColumn(0).setPreferredWidth(85);
        table.getColumnModel().getColumn(1).setPreferredWidth(105);
        table.getColumnModel().getColumn(2).setPreferredWidth(400);
        table.getColumnModel().getColumn(3).setPreferredWidth(145);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(105);
        table.getColumnModel().getColumn(6).setPreferredWidth(115);
        table.getColumnModel().getColumn(7).setPreferredWidth(75);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        tableHeader.setBackground(new Color(0xE8EEF4));
        tableHeader.setForeground(new Color(0x1F3B57));
        tableHeader.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new StripedRenderer());
        if (tableModel.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(0xD8E0E8)));
        return scrollPane;
    }

    private JComponent buildControls() {
        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(new Color(0xF7F9FB));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        buttons.setOpaque(false);

        JButton moreInfo = new JButton("More info");
        moreInfo.addActionListener(e -> showDetails());
        buttons.add(moreInfo);

        JButton edit = new JButton("Edit item");
        edit.addActionListener(e -> editSelected());
        buttons.add(edit);

        buttons.add(separator());

        JButton sortById = new JButton("Sort by ID");
        sortById.addActionListener(e -> sortById());
        buttons.add(sortById);

        JButton sortByPrice = new JButton("Sort by price");
        sortByPrice.addActionListener(e -> sortByPrice());
        buttons.add(sortByPrice);

        JButton originalOrder = new JButton("Original order");
        originalOrder.addActionListener(e -> restoreOrder());
        buttons.add(originalOrder);

        buttons.add(separator());

        JButton statistics = new JButton("Generate statistics");
        statistics.addActionListener(e -> generateStatistics());
        buttons.add(statistics);

        JButton save = new JButton("Save data");
        save.addActionListener(e -> saveData());
        buttons.add(save);

        problemsButton.addActionListener(e -> showProblems());
        buttons.add(problemsButton);

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        statusBar.setOpaque(false);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xD8E0E8)));
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        statusLabel.setForeground(new Color(0x44525E));
        statusBar.add(statusLabel);

        south.add(buttons, BorderLayout.NORTH);
        south.add(statusBar, BorderLayout.SOUTH);
        return south;
    }

    private Component separator() {
        JLabel gap = new JLabel("|");
        gap.setForeground(new Color(0xC2CCD6));
        return gap;
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    private void showDetails() {
        Collectible item = selectedItem("choose an item to see its details");
        if (item == null) {
            return;
        }
        JOptionPane.showMessageDialog(this, buildDetailComponent(item),
                "Item details - " + item.getId(), JOptionPane.INFORMATION_MESSAGE);
    }

    /** The read-only detail view used by the "More info" button. */
    public static JComponent buildDetailComponent(Collectible item) {
        JTextArea area = new JTextArea(item.getFullDetails());
        area.setEditable(false);
        area.setFont(MONO_FONT);
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(520, 250));
        return scrollPane;
    }

    private void editSelected() {
        Collectible item = selectedItem("choose an item to edit");
        if (item == null) {
            return;
        }
        JTextField priceField = new JTextField(item.getStartingPrice().toPlainString(), 14);
        JComboBox<Condition> conditionBox = new JComboBox<>(Condition.values());
        conditionBox.setSelectedItem(item.getCondition());

        JPanel form = buildEditPanel(item, priceField, conditionBox);
        int choice = JOptionPane.showConfirmDialog(this, form,
                "Edit item - " + item.getId(), JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        String problem = applyEdit(item, priceField.getText(),
                (Condition) conditionBox.getSelectedItem());
        if (problem != null) {
            JOptionPane.showMessageDialog(this, problem, "Item not changed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Applies an edit to an item, and reports what went wrong if anything did.
     *
     * <p>The decision lives here rather than inside the dialog, so the rule can
     * be tested without a display. The dialog is only a wrapper around this
     * method.</p>
     *
     * @return null when the edit was applied, otherwise the message to show
     */
    public String applyEdit(Collectible item, String priceText, Condition condition) {
        if (item == null) {
            return "No item is selected." + System.lineSeparator() + "Nothing was changed.";
        }
        if (condition == null) {
            return "Choose a condition for the item."
                    + System.lineSeparator() + "Nothing was changed.";
        }

        BigDecimal price;
        try {
            String text = priceText == null ? "" : priceText.trim();
            price = new BigDecimal(text);
        } catch (NumberFormatException e) {
            return "The starting price has to be a number, for example 12500.00."
                    + System.lineSeparator() + "Nothing was changed.";
        }

        try {
            // Both values are validated inside the model before either is
            // written, so a rejected condition cannot leave a half applied
            // price behind.
            item.updatePriceAndCondition(price, condition);
        } catch (IllegalArgumentException e) {
            return e.getMessage() + System.lineSeparator() + "Nothing was changed.";
        }

        tableModel.refresh();
        setStatus("Updated " + item.getId() + ": starting price "
                + item.formatStartingPrice() + ", condition "
                + item.getCondition().getLabel().toLowerCase() + ".");
        return null;
    }

    /** The form used by the edit dialog. */
    public static JPanel buildEditPanel(Collectible item, JTextField priceField,
                                        JComboBox<Condition> conditionBox) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Item"), c);
        c.gridx = 1;
        form.add(new JLabel(item.getId() + "  " + item.getShortDescriptor()), c);

        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Starting price"), c);
        c.gridx = 1;
        form.add(priceField, c);

        c.gridx = 0;
        c.gridy = 2;
        form.add(new JLabel("Condition"), c);
        c.gridx = 1;
        form.add(conditionBox, c);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        JLabel note = new JLabel("Only the price and the condition can be changed.");
        note.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        note.setForeground(new Color(0x66727E));
        form.add(note, c);
        return form;
    }

    private void sortById() {
        tableModel.setItems(inventory.sortedBy(Comparator.comparing(Collectible::getId)));
        setStatus("Sorted by identifier, A to Z. " + rowCountText() + ".");
    }

    private void sortByPrice() {
        tableModel.setItems(inventory.sortedBy(
                Comparator.comparing(Collectible::getStartingPrice).reversed()
                        .thenComparing(Collectible::getId)));
        setStatus("Sorted by starting price, highest first. " + rowCountText() + ".");
    }

    private void restoreOrder() {
        tableModel.setItems(inventory.getItems());
        setStatus("Back to the order the items were read in. " + rowCountText() + ".");
    }

    private void generateStatistics() {
        Path target = chooseTarget("statistics_summary.txt", "Save statistics summary",
                Path.of("output", "statistics_summary.txt"));
        if (target == null) {
            return;
        }
        try {
            writeStatistics(target);
            JOptionPane.showMessageDialog(this,
                    "The statistics summary has been written to:" + System.lineSeparator()
                            + target.toAbsolutePath(),
                    "Statistics generated", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            reportWriteFailure("statistics summary", e);
        }
    }

    /** Writes the statistics summary; separated from the dialog so it can be tested. */
    public void writeStatistics(Path target) throws IOException {
        new StatisticsReport().write(inventory, target);
        setStatus("Statistics written to " + target.toAbsolutePath() + ".");
    }

    private void saveData() {
        Path suggested = dataFile == null
                ? Path.of("data", "inventory_updated.csv")
                : dataFile.resolveSibling("inventory_updated.csv");
        Path target = chooseTarget(suggested.getFileName().toString(), "Save inventory data",
                suggested);
        if (target == null) {
            return;
        }
        try {
            int written = saveInventory(target);
            JOptionPane.showMessageDialog(this,
                    written + " records have been written to:" + System.lineSeparator()
                            + target.toAbsolutePath(),
                    "Inventory saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            reportWriteFailure("inventory file", e);
        }
    }

    /**
     * Writes what is currently on show, in the order it is shown, so that a
     * sorted view can be saved as sorted.
     */
    public int saveInventory(Path target) throws IOException {
        int written = new CsvSaver().save(tableModel.getItems(), target);
        setStatus(written + " records written to " + target.toAbsolutePath() + ".");
        return written;
    }

    private void showProblems() {
        JOptionPane.showMessageDialog(this, buildProblemComponent(describeProblems()),
                "Problems found in the data file", JOptionPane.WARNING_MESSAGE);
    }

    /** The text of the problem list, built separately from the dialog. */
    public String describeProblems() {
        StringBuilder text = new StringBuilder();
        text.append(problems.size())
                .append(problems.size() == 1 ? " record" : " records")
                .append(" could not be read. Nothing was corrected automatically:")
                .append(System.lineSeparator())
                .append("open the data file and fix the lines below.")
                .append(System.lineSeparator()).append(System.lineSeparator());
        for (ParseError problem : problems) {
            text.append(problem.toDetailedString()).append(System.lineSeparator())
                    .append(System.lineSeparator());
        }
        return text.toString();
    }

    /** The read-only problem list used by the "Problems" button. */
    public static JComponent buildProblemComponent(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(MONO_FONT);
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(640, 320));
        return scrollPane;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private Collectible selectedItem(String complaint) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please " + complaint + " first.",
                    "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return tableModel.getCollectibleAt(row);
    }

    private Path chooseTarget(String fileName, String title, Path suggested) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        chooser.setSelectedFile(suggested.toAbsolutePath().toFile());
        int choice = chooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return chooser.getSelectedFile().toPath();
    }

    private void reportWriteFailure(String what, IOException e) {
        JOptionPane.showMessageDialog(this,
                "The " + what + " could not be written:" + System.lineSeparator()
                        + e.getMessage(),
                "Could not save", JOptionPane.ERROR_MESSAGE);
    }

    private String rowCountText() {
        int rows = tableModel.getRowCount();
        return rows + (rows == 1 ? " item" : " items") + " shown";
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    public String getStatus() {
        return statusLabel.getText();
    }

    /** The table model, so that the harness can read what is on show. */
    public CollectibleTableModel getTableModel() {
        return tableModel;
    }

    /** The table itself, so that a system test can select a row. */
    public JTable getTable() {
        return table;
    }

    public boolean isProblemsButtonEnabled() {
        return problemsButton.isEnabled();
    }

    /** Paints every other row a very light grey so wide rows stay readable. */
    private static class StripedRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component component = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                component.setBackground(row % 2 == 0 ? Color.WHITE : STRIPE);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return component;
        }
    }
}
