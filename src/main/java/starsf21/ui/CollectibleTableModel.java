package starsf21.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import starsf21.model.Collectible;

/**
 * Adapts the inventory to the Swing table.
 *
 * <p>The model holds its own copy of the item list, so the order shown on
 * screen can be changed by the sort buttons without disturbing the inventory
 * itself. The table therefore only ever displays strings that are ready to
 * read; no formatting decisions leak into the view.</p>
 */
public class CollectibleTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
        "ID", "Type", "Item", "Owner", "Condition",
        "Starting price", "Years (low - high)", "Mid year"
    };

    private final transient List<Collectible> items = new ArrayList<>();

    /** Replaces everything on show, e.g. after a sort or a reload. */
    public void setItems(List<Collectible> newItems) {
        items.clear();
        items.addAll(newItems);
        fireTableDataChanged();
    }

    /** Re-reads the current items, e.g. after one of them has been edited. */
    public void refresh() {
        fireTableDataChanged();
    }

    public Collectible getCollectibleAt(int row) {
        return items.get(row);
    }

    /** A read-only copy of what is on show, in the order it is on show. */
    public List<Collectible> getItems() {
        return List.copyOf(items);
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Collectible item = items.get(row);
        switch (column) {
            case 0:
                return item.getId();
            case 1:
                return item.getTypeLabel();
            case 2:
                return item.getShortDescriptor();
            case 3:
                return item.getOwner();
            case 4:
                return item.getCondition().getLabel();
            case 5:
                return item.formatStartingPrice();
            case 6:
                return item.getYearEstimate().getLowEstimate()
                        + " - " + item.getYearEstimate().getHighEstimate();
            case 7:
                return item.getYearEstimate().getMiddleEstimate();
            default:
                return "";
        }
    }
}
