package org.example.structure;

import org.example.model.Contact;

public class Tree implements ContactBook {

    private static final class Node {
        String[] key = new String[0];
        Node[] value = new Node[0];
        boolean endWord = false;
        Contact contact = null;
    }

    private Node root = new Node();
    private int count = 0;
    private String lastPath = "";

    public synchronized String getLastPath() {
        return lastPath;
    }

    public synchronized NodeView snapshot() {
        return snapshotOf(root, "", "");
    }

    private NodeView snapshotOf(Node node, String letter, String path) {
        NodeView[] children = new NodeView[node.value.length];

        for (int i = 0; i < node.value.length; i++) {
            String childrenLetter = node.key[i];
            children[i] = snapshotOf(node.value[i], childrenLetter, path + childrenLetter);
        }
        return new NodeView(letter, path, node.endWord, children);
    }

    public static String normalize(String name) {
        if (name == null) {
            return "";
        }
        return name.trim().toLowerCase();
    }

    @Override
    public synchronized void add(Contact contact) {
        if (contact == null) {
            return;
        }

        String word = normalize(contact.getName());
        if (word.isEmpty()) {
            return;
        }

        Node current = root;

        for (int i = 0; i < word.length(); i++) {
            String ch = String.valueOf(word.charAt(i));
            int index = findIndex(current.key, ch);

            if (index != -1) {
                current = current.value[index];
            } else {
                Node newNode = new Node();
                current.key = appendString(current.key, ch);
                current.value = appendNode(current.value, newNode);
                current = newNode;
            }
        }

        if (!current.endWord) {
            count++;
        }
        current.endWord = true;
        current.contact = contact;
        lastPath = word;
    }

    @Override
    public synchronized Contact findByName(String name) {
        String normalizedName = normalize(name);
        if (normalizedName.isEmpty()) {
            return null;
        }

        Node node = findNode(normalizedName);
        if (node != null && node.endWord) {
            return node.contact;
        }
        return null;
    }

    @Override
    public synchronized boolean removeByName(String name) {
        String normalizedName = normalize(name);
        if (normalizedName.isEmpty()) {
            return false;
        }
        return deleteRecursive(root, normalizedName, 0);
    }
    private int collect(Node node, Contact[] result, int pos) {
        if (node.endWord) {
            result[pos] = node.contact;
            pos++;
        }

        for (Node child : node.value) {
            pos = collect(child, result, pos);
        }
        return pos;
    }

    @Override
    public synchronized Contact[] autocomplete(String prefix) {
        String normalizedPrefix = normalize(prefix);
        Node node = findNode(normalizedPrefix);
        if (node == null) return new Contact[0];

        int n = countInSubtree(node);
        Contact[] result = new Contact[n];
        collect(node, result, 0);
        return result;
    }

    @Override
    public synchronized int countByPrefix(String prefix) {
        String normalizedPrefix = normalize(prefix);
        Node node = findNode(normalizedPrefix);
        if (node == null) return 0;

        return countInSubtree(node);
    }

    @Override
    public synchronized int size() {
        return count;
    }

    @Override
    public synchronized void clear() {
        root = new Node();
        count = 0;
        lastPath = "";
    }

    private int findIndex(String[] keys, String target) {
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(target)) {
                return i;
            }
        }
        return -1;
    }

    private Node findNode(String word) {
        Node current = root;
        for (int i = 0; i < word.length(); i++) {
            String ch = String.valueOf(word.charAt(i));
            int index = findIndex(current.key, ch);
            if (index == -1) {
                lastPath = word.substring(0, i);
                return null;
            }
            current = current.value[index];
        }
        lastPath = word;
        return current;
    }

    private String[] appendString(String[] array, String element) {
        String[] newArray = new String[array.length + 1];
        for (int i = 0; i < array.length; i++) {
            newArray[i] = array[i];
        }
        newArray[array.length] = element;
        return newArray;
    }

    private Node[] appendNode(Node[] array, Node element) {
        Node[] newArray = new Node[array.length + 1];
        for (int i = 0; i < array.length; i++) {
            newArray[i] = array[i];
        }
        newArray[array.length] = element;
        return newArray;
    }

    private String[] removeStringAt(String[] array, int index) {
        String[] newArray = new String[array.length - 1];
        for (int i = 0, j = 0; i < array.length; i++) {
            if (i == index) continue;
            newArray[j++] = array[i];
        }
        return newArray;
    }
    
    private Node[] removeNodeAt(Node[] array, int index) {
        Node[] newArray = new Node[array.length - 1];
        for (int i = 0, j = 0; i < array.length; i++) {
            if (i == index) continue;
            newArray[j++] = array[i];
        }
        return newArray;
    }

    private boolean deleteRecursive(Node current, String title, int depth) {
        if (depth == title.length()) {
            lastPath = title;
            if (!current.endWord) {
                return false;
            }
            current.endWord = false;
            current.contact = null;
            count--;
            return true;
        }

        String ch = String.valueOf(title.charAt(depth));
        int index = findIndex(current.key, ch);
        if (index == -1) {
            lastPath = title.substring(0, depth);
            return false;
        }

        Node nextNode = current.value[index];
        boolean shouldDelete = deleteRecursive(nextNode, title, depth + 1);

        if (shouldDelete && !nextNode.endWord && nextNode.key.length == 0) {
            current.key = removeStringAt(current.key, index);
            current.value = removeNodeAt(current.value, index);
        }

        return shouldDelete;
    }

    private int countInSubtree(Node node) {
        int total = node.endWord ? 1: 0;
        for (Node child : node.value) {
            total += countInSubtree(child);
        }
        return total;
    }


}