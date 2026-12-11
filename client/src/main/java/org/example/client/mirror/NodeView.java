package org.example.client.mirror;

/** Узел отражения дерева: то, что нужно для рисования. */
public record NodeView(String letter, String path, boolean endWord, NodeView[] children) {
}