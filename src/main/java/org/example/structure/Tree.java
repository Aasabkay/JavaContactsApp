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

    public void insertion(String word, Contact contact) {
        if (word == null || word.isEmpty() || contact == null) {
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
    }

    @Override
    public Contact Search(String word) {
        if (word == null || word.isEmpty()) {
            return null;
        }

        Node node = findNode(word);
        if (node != null && node.endWord) {
            return node.contact;
        }
        return null;
    }

    @Override
    public boolean Delete(String title) {
        if (title == null || title.isEmpty()) {
            return false;
        }
        return deleteRecursive(root, title, 0);
    }
    @Override
    public void autocomplete(String pref) {
        if (pref == null) return;

        Node prefNode = findNode(pref);
        if (prefNode != null) {
            printContactsRecursive(prefNode);
        }
    }

    @Override
    public int size() {
        return count;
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
                return null;
            }
            current = current.value[index];
        }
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

    private void printContactsRecursive(Node node) {
        if (node.endWord && node.contact != null) {
            System.out.println(node.contact);
        }
        for (Node child : node.value) {
            printContactsRecursive(child);
        }
    }
}