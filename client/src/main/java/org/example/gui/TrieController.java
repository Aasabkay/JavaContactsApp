package org.example.client.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Window;
import org.example.client.api.ApiClient;
import org.example.client.api.ContactDto;
import org.example.client.api.ContactTypes;
import org.example.client.api.NotFoundApiException;
import org.example.client.mirror.MirrorTree;
import org.example.client.mirror.NodeView;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class TrieController {

    private static final int MAX_LISTED_RESULTS = 200;

    private final ApiClient api = AppContext.api();
    private final TrieDrawer drawer = new TrieDrawer();

    @FXML private Node root;
    @FXML private TextField nameField;
    @FXML private TextArea resultArea;
    @FXML private Canvas canvas;
    @FXML private Label sizeLabel;
    @FXML private Label statusLabel;

    private MirrorTree mirror = new MirrorTree();
    private String viewPrefix = "";
    private String highlight = "";

    @FXML
    public void initialize() {
        redraw();
        reload();
    }

    /** Забирает все контакты с сервера и строит по ним отражение дерева (тяжёлое в фоне). */
    private void reload() {
        Async.call(root, statusLabel, () -> {
            MirrorTree fresh = new MirrorTree();
            for (ContactDto contact : api.findAll(null, null, null)) {
                fresh.add(contact.name());
            }
            return fresh;
        }, fresh -> {
            mirror = fresh;
            redraw();
        });
    }

    @FXML
    protected void onFindClick() {
        String name = nameField.getText();
        highlight = MirrorTree.normalize(name);
        Async.call(root, statusLabel, () -> api.findByName(name), found -> {
            resultArea.setText(found
                    .map(contact -> "Найден контакт:\n" + describe(contact))
                    .orElse("Контакт «" + name + "» не найден."));
            redraw();
        });
    }

    @FXML
    protected void onRemoveClick() {
        String name = nameField.getText();
        highlight = MirrorTree.normalize(name);
        Async.call(root, statusLabel, () -> {
            try {
                api.delete(name);
                return true;
            } catch (NotFoundApiException e) {
                return false;
            }
        }, removed -> {
            resultArea.setText(removed
                    ? "Контакт «" + name + "» удалён."
                    : "Контакт «" + name + "» не найден, удалять нечего.");
            reload();
        });
    }

    @FXML
    protected void onAutocompleteClick() {
        String prefix = nameField.getText();
        highlight = MirrorTree.normalize(prefix);
        Async.call(root, statusLabel, () -> api.search(prefix), found -> {
            resultArea.setText(listing(prefix, found));
            redraw();
        });
    }

    @FXML
    protected void onCountClick() {
        String prefix = nameField.getText();
        highlight = MirrorTree.normalize(prefix);
        Async.call(root, statusLabel, () -> api.count(prefix), count -> {
            resultArea.setText("Контактов в поддереве «" + prefix + "»: " + count);
            redraw();
        });
    }

    @FXML
    protected void onAddClick(ActionEvent event) {
        ContactDto contact = ContactDialog.show(windowOf(event), "Добавление контакта", null);
        if (contact == null) {
            return;
        }
        highlight = MirrorTree.normalize(contact.name());
        Async.call(root, statusLabel, () -> api.create(contact), created -> {
            resultArea.setText("Добавлен контакт:\n" + describe(created));
            reload();
        });
    }

    @FXML
    protected void onShowSubtreeClick() {
        viewPrefix = MirrorTree.normalize(nameField.getText());
        redraw();
    }

    @FXML
    protected void onShowWholeTreeClick() {
        viewPrefix = "";
        redraw();
    }

    @FXML
    protected void onRefreshClick() {
        reload();
    }

    @FXML
    protected void onBackClick(ActionEvent event) throws IOException {
        Parent main = FXMLLoader.load(Objects.requireNonNull(TrieController.class.getResource("main-view.fxml")));
        ((Node) event.getSource()).getScene().setRoot(main);
    }

    private void redraw() {
        NodeView shown = findView(mirror.snapshot(), viewPrefix);
        if (shown == null) {
            drawer.drawMessage(canvas, "Префикса «" + viewPrefix + "» в дереве нет.");
        } else {
            drawer.draw(canvas, shown, highlight);
        }
        sizeLabel.setText("Контактов на сервере: " + mirror.size()
                + (viewPrefix.isEmpty() ? "" : "   |   показано поддерево «" + viewPrefix + "»"));
    }

    private static NodeView findView(NodeView root, String prefix) {
        NodeView current = root;
        for (int i = 0; i < prefix.length() && current != null; i++) {
            String letter = String.valueOf(prefix.charAt(i));
            NodeView next = null;
            for (NodeView child : current.children()) {
                if (child.letter().equals(letter)) {
                    next = child;
                }
            }
            current = next;
        }
        return current;
    }

    private static String listing(String prefix, List<ContactDto> found) {
        StringBuilder text = new StringBuilder("Имена с префиксом «" + prefix + "»: " + found.size() + "\n\n");
        int shown = Math.min(found.size(), MAX_LISTED_RESULTS);
        for (int i = 0; i < shown; i++) {
            text.append(found.get(i).name()).append('\n');
        }
        if (found.size() > shown) {
            text.append("... и ещё ").append(found.size() - shown);
        }
        return text.toString();
    }

    private static String describe(ContactDto contact) {
        return contact.name() + "\nТип: " + ContactTypes.label(contact.type())
                + "\nТелефон: " + contact.phone()
                + "\nОрганизация: " + contact.organization()
                + "\nЗаметка: " + contact.note();
    }

    private static Window windowOf(ActionEvent event) {
        return ((Node) event.getSource()).getScene().getWindow();
    }
}