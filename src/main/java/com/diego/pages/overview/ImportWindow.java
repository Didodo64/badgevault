package com.diego.pages.overview;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.upload.UploadDropZone;
import com.vaadin.flow.component.upload.UploadManager;
import com.vaadin.flow.server.streams.UploadHandler;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Step 6: «Import Collection» overlay: drop or browse a JSON file, check what it contains, then import. */
class ImportWindow extends Div {

    static final long MAX_FILE_SIZE = 1024L * 1024;

    final NativeButton importButton = VaultUi.pill("Import", "", "window-primary");
    final NativeButton cancel = VaultUi.pill("Cancel", "", "window-secondary");
    private final Span fileName = VaultUi.text("No file attached yet", "file-name");
    private final Span fileInfo = VaultUi.text("Drop or browse a JSON file above", "file-info");
    private final NativeButton remove = new NativeButton();
    private final Div fileChip;
    private final UploadManager manager;
    List<BadgeCollection> collections = List.of();

    ImportWindow(Runnable onCancel, Consumer<List<BadgeCollection>> onImport) {
        addClassNames("vault-window", "import-window");
        getElement().setAttribute("role", "dialog");
        getElement().setAttribute("aria-label", "Import Collection");

        var ui = UI.getCurrentOrThrow();
        manager = new UploadManager(this, UploadHandler.inMemory((meta, bytes) ->
                ui.access(() -> attach(meta.fileName(), bytes))));
        manager.setMaxFiles(1);
        manager.setMaxFileSize(MAX_FILE_SIZE);
        manager.setAcceptedFileExtensions(".json");
        manager.addFileRejectedListener(e -> showError(e.getFileName(), "Only JSON files up to 1 MB"));

        var title = new Span(VaultUi.icon(VaultUi.UPLOAD), new Span("Import Collection"));
        title.addClassName("window-title");

        var dropContent = new Div(VaultUi.withClass(VaultUi.icon("images/add/upload-large.svg"), "drop-icon"),
                VaultUi.text("Drop a JSON file here", "drop-label"),
                VaultUi.uploadButton("Browse…", "", manager, "drop-browse"));
        dropContent.addClassName("drop-content");
        var dropZone = new UploadDropZone(dropContent, manager);
        dropZone.addClassName("drop-zone");

        remove.add(VaultUi.icon("images/add/remove.svg"));
        remove.addClassName("file-remove");
        remove.setAriaLabel("Remove file");
        remove.addClickListener(e -> clear());

        var info = new Div(fileName, fileInfo);
        info.addClassName("file-text");
        fileChip = new Div(VaultUi.text("{ }", "file-badge"), info, remove);
        fileChip.addClassName("file-chip");
        var attached = new Div(new Span("Attached file:"), fileChip);
        attached.addClassName("window-field");

        cancel.addClickListener(e -> onCancel.run());
        importButton.addClickListener(e -> onImport.accept(collections));
        var actions = new Div(cancel, importButton);
        actions.addClassName("window-actions");

        add(title, dropZone, attached, actions);
        clear();
    }

    void attach(String name, byte[] json) {
        try {
            collections = CollectionImport.parse(json);
            fileName.setText(name);
            int n = collections.size();
            fileInfo.setText(size(json.length) + "  ·  " + n + (n == 1 ? " collection found" : " collections found"));
            fileChip.setClassName("attached", true);
            fileChip.removeClassName("error");
            remove.setVisible(true);
            importButton.setEnabled(true);
            manager.clearFileList();
        } catch (IllegalArgumentException e) {
            showError(name, e.getMessage());
        }
    }

    private void showError(String name, String message) {
        collections = List.of();
        fileName.setText(name);
        fileInfo.setText(message);
        fileChip.addClassNames("attached", "error");
        remove.setVisible(true);
        importButton.setEnabled(false);
        manager.clearFileList();
    }

    private void clear() {
        collections = List.of();
        fileName.setText("No file attached yet");
        fileInfo.setText("Drop or browse a JSON file above");
        fileChip.removeClassNames("attached", "error");
        remove.setVisible(false);
        importButton.setEnabled(false);
        manager.clearFileList(); // lets the user pick another file
    }

    private static String size(int bytes) {
        return bytes < 1024 ? bytes + " B" : String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0);
    }
}
