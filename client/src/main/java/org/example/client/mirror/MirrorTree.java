package org.example.client.mirror;

import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;

/**
 * Локальное «отражение» префиксного дерева, построенное по именам контактов с сервера.
 * Нужно только для рисования: все операции над данными выполняются через сеть.
 */
public final class MirrorTree {

    private static final class Node {
        final TreeMap<Character, Node> children = new TreeMap<>();
        boolean endWord;
    }

    private final Node root = new Node();
    private int size;

    public static MirrorTree of(Collection<String> names) {
        MirrorTree tree = new MirrorTree();
        for (String name : names) {
            tree.add(name);
        }
        return tree;
    }

    /** Те же правила, что у сервера: пробелы по краям обрезаются, регистр не важен. */
    public static String normalize(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }

    public void add(String name) {
        String word = normalize(name);
        if (word.isEmpty()) {
            return;
        }
        Node current = root;
        for (int i = 0; i < word.length(); i++) {
            current = current.children.computeIfAbsent(word.charAt(i), letter -> new Node());
        }
        if (!current.endWord) {
            size++;
        }
        current.endWord = true;
    }

    /** Сколько разных имён в дереве. */
    public int size() {
        return size;
    }

    public NodeView snapshot() {
        return snapshotOf(root, "", "");
    }

    private static NodeView snapshotOf(Node node, String letter, String path) {
        NodeView[] children = new NodeView[node.children.size()];
        int index = 0;
        for (Map.Entry<Character, Node> entry : node.children.entrySet()) {
            String childLetter = String.valueOf(entry.getKey());
            children[index++] = snapshotOf(entry.getValue(), childLetter, path + childLetter);
        }
        return new NodeView(letter, path, node.endWord, children);
    }
}