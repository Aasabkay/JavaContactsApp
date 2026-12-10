package org.example.gui;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import org.example.structure.NodeView;

public final class TrieDrawer {

    public static final int MAX_LEAVES = 250;

    private static final double RADIUS = 11;
    private static final double LEVEL_HEIGHT = 46;
    private static final double LEAF_WIDTH = 26;
    private static final double MARGIN = 24;
    private static final double MIN_WIDTH = 600;
    private static final double MESSAGE_HEIGHT = 120;

    private static final Color EDGE = Color.web("#9e9e9e");
    private static final Color NODE_FILL = Color.WHITE;
    private static final Color NODE_STROKE = Color.web("#555555");
    private static final Color HIGHLIGHT = Color.web("#f5a623");
    private static final Color TERMINAL_STROKE = Color.web("#1e5bd6");
    private static final Color TEXT = Color.BLACK;

    private record Placed(NodeView view, double x, double y, Placed[] children) {
    }

    private double nextLeafX;

    public boolean draw(Canvas canvas, NodeView root, String highlightPath) {
        int leaves = countLeaves(root);
        if (leaves > MAX_LEAVES) {
            drawMessage(canvas, "Дерево слишком большое для отображения (листьев: " + leaves + ", максимум "
                    + MAX_LEAVES + ").\nВведите префикс и нажмите «Показать поддерево».");
            return false;
        }

        int height = height(root);
        canvas.setWidth(Math.max(MIN_WIDTH, 2 * MARGIN + leaves * LEAF_WIDTH));
        canvas.setHeight(2 * MARGIN + (height - 1) * LEVEL_HEIGHT);

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        nextLeafX = MARGIN + LEAF_WIDTH / 2;
        Placed placed = place(root, 0);
        drawEdges(g, placed, highlightPath);
        drawNodes(g, placed, highlightPath);
        return true;
    }

    public void drawMessage(Canvas canvas, String message) {
        canvas.setWidth(MIN_WIDTH);
        canvas.setHeight(MESSAGE_HEIGHT);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setFill(TEXT);
        g.setFont(Font.font(14));
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.TOP);
        g.fillText(message, MARGIN, MARGIN);
    }

    private Placed place(NodeView node, int depth) {
        double y = MARGIN + depth * LEVEL_HEIGHT;
        NodeView[] views = node.children();
        Placed[] children = new Placed[views.length];

        if (views.length == 0) {
            double x = nextLeafX;
            nextLeafX += LEAF_WIDTH;
            return new Placed(node, x, y, children);
        }
        for (int i = 0; i < views.length; i++) {
            children[i] = place(views[i], depth + 1);
        }
        double x = (children[0].x() + children[children.length - 1].x()) / 2;
        return new Placed(node, x, y, children);
    }

    private void drawEdges(GraphicsContext g, Placed node, String highlightPath) {
        for (Placed child : node.children()) {
            boolean visited = isVisited(child.view(), highlightPath);
            g.setStroke(visited ? HIGHLIGHT : EDGE);
            g.setLineWidth(visited ? 3 : 1);
            g.strokeLine(node.x(), node.y(), child.x(), child.y());
            drawEdges(g, child, highlightPath);
        }
    }

    private void drawNodes(GraphicsContext g, Placed node, String highlightPath) {
        NodeView view = node.view();
        double x = node.x();
        double y = node.y();

        g.setFill(isVisited(view, highlightPath) ? HIGHLIGHT : NODE_FILL);
        g.fillOval(x - RADIUS, y - RADIUS, 2 * RADIUS, 2 * RADIUS);

        boolean terminal = view.endWord();
        g.setStroke(terminal ? TERMINAL_STROKE : NODE_STROKE);
        g.setLineWidth(terminal ? 3 : 1);
        g.strokeOval(x - RADIUS, y - RADIUS, 2 * RADIUS, 2 * RADIUS);

        g.setFill(TEXT);
        g.setFont(Font.font(13));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(label(view), x, y);

        for (Placed child : node.children()) {
            drawNodes(g, child, highlightPath);
        }
    }

    private static boolean isVisited(NodeView view, String highlightPath) {
        return highlightPath.startsWith(view.path());
    }

    private static String label(NodeView view) {
        if (view.path().isEmpty()) {
            return "•";
        }
        return view.letter().equals(" ") ? "␣" : view.letter();
    }

    private static int countLeaves(NodeView node) {
        if (node.children().length == 0) {
            return 1;
        }
        int total = 0;
        for (NodeView child : node.children()) {
            total += countLeaves(child);
        }
        return total;
    }

    private static int height(NodeView node) {
        int max = 0;
        for (NodeView child : node.children()) {
            max = Math.max(max, height(child));
        }
        return max + 1;
    }
}
