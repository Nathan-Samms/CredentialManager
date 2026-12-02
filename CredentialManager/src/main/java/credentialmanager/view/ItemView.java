package credentialmanager.view;

import credentialmanager.model.Credential;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * @author Jordan Parmer, Nathan Samms
 * Represents the view layer for M3, presents the output as part of a Swing GUI.
 */
public class ItemView extends JFrame {

    private static final Color ERROR_COLOR = new Color(176, 0, 32);

    private final JTextField siteUrlField = new JTextField(30);
    private final JTextField usernameField = new JTextField(30);
    private final JPasswordField passwordField = new JPasswordField(30);
    private final JTextField notesField = new JTextField(30);
    private final JTextField rotationDaysField = new JTextField("90", 6);
    private final JCheckBox favoriteBox = new JCheckBox("Favorite");

    private final JButton createButton = new JButton("Create");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton copyButton = new JButton("Copy Password");
    private final JButton clearButton = new JButton("Clear");

    private final ItemTableModel tableModel = new ItemTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel("Ready.");
    private final Color normalStatusColor = statusLabel.getForeground();

    public ItemView() {
        super("Credential Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 620);
        setMinimumSize(new Dimension(700, 500));
        setLayout(new BorderLayout());

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildStatusPanel(), BorderLayout.SOUTH);

        setLocationRelativeTo(null);
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Welcome to Credential Manager", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        top.add(title, BorderLayout.NORTH);

        top.add(buildFormPanel(), BorderLayout.CENTER);
        top.add(buildButtonPanel(), BorderLayout.SOUTH);
        return top;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Credential details"));

        addRow(form, 0, "Site URL:", siteUrlField);
        addRow(form, 1, "Username:", usernameField);
        addRow(form, 2, "Password:", passwordField);
        addRow(form, 3, "Notes:", notesField);

        JPanel rotationRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rotationRow.add(rotationDaysField);
        rotationRow.add(favoriteBox);
        addRow(form, 4, "Rotate days:", rotationRow);
        return form;
    }

    private void addRow(JPanel form, int row, String labelText, Component field) {
        GridBagConstraints label = new GridBagConstraints();
        label.gridx = 0;
        label.gridy = row;
        label.anchor = GridBagConstraints.EAST;
        label.insets = new Insets(3, 8, 3, 6);
        form.add(new JLabel(labelText), label);

        GridBagConstraints input = new GridBagConstraints();
        input.gridx = 1;
        input.gridy = row;
        input.weightx = 1.0;
        input.anchor = GridBagConstraints.WEST;
        input.fill = (field instanceof JPanel) ? GridBagConstraints.NONE : GridBagConstraints.HORIZONTAL;
        input.insets = new Insets(3, 0, 3, 8);
        form.add(field, input);
    }

    private JPanel buildButtonPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(copyButton);
        buttons.add(clearButton);
        return buttons;
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(4).setPreferredWidth(50);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Stored credentials"));
        return scroll;
    }

    private JPanel buildStatusPanel() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        status.add(new JLabel("Status: "), BorderLayout.WEST);
        status.add(statusLabel, BorderLayout.CENTER);
        return status;
    }

    public void addCreateListener(ActionListener listener) {
        createButton.addActionListener(listener);
    }

    public void addUpdateListener(ActionListener listener) {
        updateButton.addActionListener(listener);
    }

    public void addDeleteListener(ActionListener listener) {
        deleteButton.addActionListener(listener);
    }

    public void addCopyListener(ActionListener listener) {
        copyButton.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener) {
        clearButton.addActionListener(listener);
    }

    public void addSelectionListener(ListSelectionListener listener) {
        table.getSelectionModel().addListSelectionListener(listener);
    }

    public String getSiteUrlText() {
        return siteUrlField.getText();
    }

    public String getUsernameText() {
        return usernameField.getText();
    }

    public String getPasswordText() {
        return new String(passwordField.getPassword());
    }

    public String getNotesText() {
        return notesField.getText();
    }

    public String getRotationDaysText() {
        return rotationDaysField.getText();
    }

    public boolean isFavoriteChecked() {
        return favoriteBox.isSelected();
    }

    //ID OR 0
    public int getSelectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return 0;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        return tableModel.getCredentialAt(modelRow).getId();
    }

    //Redraw table
    public void refreshTable(List<Credential> credentials) {
        tableModel.setCredentials(credentials);
    }

    //Load one credential
    public void loadForm(Credential credential) {
        siteUrlField.setText(credential.getSiteUrl());
        usernameField.setText(credential.getUsername());
        passwordField.setText(credential.getPassword());
        notesField.setText(credential.getNotes());
        rotationDaysField.setText(String.valueOf(credential.getRotationDays()));
        favoriteBox.setSelected(credential.isFavorite());
    }

    //Empty form
    public void clearForm() {
        siteUrlField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        notesField.setText("");
        rotationDaysField.setText("90");
        favoriteBox.setSelected(false);
    }

    public void clearSelection() {
        table.clearSelection();
    }

    //Shows msg in status area
    public void setStatus(String message, boolean error) {
        statusLabel.setText(message);
        statusLabel.setForeground(error ? ERROR_COLOR : normalStatusColor);
    }

    //Delete confirmation
    public boolean confirmDelete(String description) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete the credential for " + description + "?\nThis cannot be undone.",
                "Confirm delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }
}