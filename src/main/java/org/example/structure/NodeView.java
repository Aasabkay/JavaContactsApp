package org.example.structure;

public record NodeView(String letter, String path, boolean endWord, NodeView[] children) {

}