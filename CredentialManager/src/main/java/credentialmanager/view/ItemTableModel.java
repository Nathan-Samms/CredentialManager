package credentialmanager.view;

import credentialmanager.model.Credential;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Jordan Parmer, Nathan Samms
 * Provides a model for the credential table, presented in the View layer as part of the GUI.
 */
public class ItemTableModel extends AbstractTableModel {

    private static final String[] COLUMNS =
            {"Site URL", "Username", "Password", "Notes", "Days", "Favorite"};
    private static final String MASK = "**********";

    private List<Credential> rows = new ArrayList<>();

    public void setCredentials(List<Credential> credentials) {
        rows = new ArrayList<>(credentials);
        fireTableDataChanged();
    }

    public Credential getCredentialAt(int row) {
        return rows.get(row);
    }

    @Override
    public int getRowCount() {
        return rows.size();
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
    public Class<?> getColumnClass(int column) {
        switch (column) {
            case 4:
                return Integer.class;
            case 5:
                return Boolean.class;
            default:
                return String.class;
        }
    }

    @Override
    public Object getValueAt(int row, int column) {
        Credential c = rows.get(row);
        switch (column) {
            case 0:
                return c.getSiteUrl();
            case 1:
                return c.getUsername();
            case 2:
                return MASK;
            case 3:
                return c.getNotes();
            case 4:
                return c.getRotationDays();
            case 5:
                return c.isFavorite();
            default:
                return "";
        }
    }
}
