package credentialmanager.controller;

import credentialmanager.model.Credential;
import credentialmanager.model.CredentialRepository;
import credentialmanager.model.VaultException;
import credentialmanager.view.ItemView;

import javax.swing.Timer;
import javax.swing.event.ListSelectionEvent;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;

/**
 * @author Jordan Parmer, Nathan Samms
 * Represents the controller layer for M3, connecting the View layer and Model layer.
 */
public class ItemController {

    private static final int CLIPBOARD_CLEAR_MS = 30_000;

    private final CredentialRepository repository;
    private final ItemView view;

    private Timer clipboardTimer;
    private String lastCopiedPassword;

    public ItemController(CredentialRepository repository, ItemView view) {
        this.repository = repository;
        this.view = view;

        view.addCreateListener(e -> onCreate());
        view.addUpdateListener(e -> onUpdate());
        view.addDeleteListener(e -> onDelete());
        view.addCopyListener(e -> onCopyPassword());
        view.addClearListener(e -> onClear());
        view.addSelectionListener(this::onSelectionChanged);

        refreshTable();
        view.setStatus("Ready.", false);
    }

    private void onCreate() {
        try {
            Credential credential = readForm(0);
            Credential saved = repository.save(credential);
            refreshTable();
            view.clearForm();
            view.clearSelection();
            view.setStatus("Saved " + saved.getSiteUrl() + " (id " + saved.getId() + ").", false);
        } catch (IllegalArgumentException e) {
            view.setStatus(e.getMessage(), true);     //Nothing stored
        } catch (VaultException e) {
            view.setStatus("Could not save: " + e.getMessage(), true);
        }
    }

    private void onUpdate() {
        int id = view.getSelectedId();
        if (id == 0) {
            view.setStatus("Nothing selected. Pick a credential in the table first.", true);
            return;
        }
        try {
            Credential credential = readForm(id);
            repository.save(credential);
            refreshTable();
            view.clearForm();
            view.clearSelection();
            view.setStatus("Updated " + credential.getSiteUrl() + ".", false);
        } catch (IllegalArgumentException e) {
            view.setStatus(e.getMessage(), true);
        } catch (VaultException e) {
            view.setStatus("Could not update: " + e.getMessage(), true);
        }
    }

    private void onDelete() {
        int id = view.getSelectedId();
        if (id == 0) {
            view.setStatus("Nothing selected. Pick a credential in the table first.", true);
            return;
        }
        Credential existing = repository.findById(id);
        String label = (existing == null) ? "id " + id : existing.getSiteUrl();

        if (!view.confirmDelete(label)) {
            view.setStatus("Delete cancelled.", false);
            return;
        }
        try {
            repository.deleteById(id);
            refreshTable();
            view.clearForm();
            view.clearSelection();
            view.setStatus("Deleted " + label + ".", false);
        } catch (VaultException e) {
            view.setStatus("Could not delete: " + e.getMessage(), true);
        }
    }

    private void onClear() {
        view.clearForm();
        view.clearSelection();
        view.setStatus("Form cleared.", false);
    }

    private void onSelectionChanged(ListSelectionEvent event) {
        if (event.getValueIsAdjusting()) {
            return;
        }
        int id = view.getSelectedId();
        if (id == 0) {
            return;
        }
        Credential selected = repository.findById(id);
        if (selected != null) {
            view.loadForm(selected);
            view.setStatus("Loaded " + selected.getSiteUrl() + ". Edit and press Update.", false);
        }
    }


    private void onCopyPassword() {
        int id = view.getSelectedId();
        if (id == 0) {
            view.setStatus("Nothing selected. Pick a credential in the table first.", true);
            return;
        }
        Credential selected = repository.findById(id);
        if (selected == null) {
            view.setStatus("That credential no longer exists.", true);
            return;
        }
        try {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(new StringSelection(selected.getPassword()), null);
            lastCopiedPassword = selected.getPassword();
            startClipboardTimer(clipboard);
            view.setStatus("Password copied. The clipboard clears in 30 seconds.", false);
        } catch (IllegalStateException e) {
            view.setStatus("The clipboard is not available right now.", true);
        }
    }

    private void startClipboardTimer(Clipboard clipboard) {
        if (clipboardTimer != null) {
            clipboardTimer.stop();
        }
        clipboardTimer = new Timer(CLIPBOARD_CLEAR_MS, e -> clearClipboardIfStillOurs(clipboard));
        clipboardTimer.setRepeats(false);
        clipboardTimer.start();
    }

    private void clearClipboardIfStillOurs(Clipboard clipboard) {
        try {
            if (lastCopiedPassword != null
                    && clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)
                    && lastCopiedPassword.equals(clipboard.getData(DataFlavor.stringFlavor))) {
                clipboard.setContents(new StringSelection(""), null);
                view.setStatus("Clipboard cleared.", false);
            }
        } catch (UnsupportedFlavorException | IOException | IllegalStateException e) {
            view.setStatus("Could not clear the clipboard automatically.", true);
        } finally {
            lastCopiedPassword = null;
        }
    }

    private void refreshTable() {
        view.refreshTable(repository.findAll());
    }


    private Credential readForm(int id) {
        int rotationDays = parseRotationDays(view.getRotationDaysText());
        return new Credential(id,
                view.getSiteUrlText(),
                view.getUsernameText(),
                view.getPasswordText(),
                view.getNotesText(),
                rotationDays,
                view.isFavoriteChecked());
    }

    private int parseRotationDays(String text) {
        String trimmed = (text == null) ? "" : text.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Rotation days is required.");
        }
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Rotation days must be a whole number, for example 90.");
        }
    }
}