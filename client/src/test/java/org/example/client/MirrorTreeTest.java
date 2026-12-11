package org.example.client;

import org.example.client.mirror.MirrorTree;
import org.example.client.mirror.NodeView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MirrorTreeTest {

    private static NodeView child(NodeView node, char letter) {
        for (NodeView candidate : node.children()) {
            if (candidate.letter().equals(String.valueOf(letter))) {
                return candidate;
            }
        }
        return null;
    }

    @Test
    void size_counts_distinct_names_ignoring_case_and_spaces() {
        MirrorTree tree = MirrorTree.of(List.of("Петров", " петров ", "ИВАНОВ"));

        assertEquals(2, tree.size());
    }

    @Test
    void blank_names_are_ignored() {
        MirrorTree tree = MirrorTree.of(List.of("  ", ""));

        assertEquals(0, tree.size());
        assertEquals(0, tree.snapshot().children().length);
    }

    @Test
    void snapshot_builds_path_to_each_letter() {
        NodeView root = MirrorTree.of(List.of("аб")).snapshot();

        NodeView a = child(root, 'а');
        NodeView b = child(a, 'б');

        assertEquals("а", a.path());
        assertEquals("аб", b.path());
    }

    @Test
    void only_last_letter_of_name_is_end_of_word() {
        NodeView root = MirrorTree.of(List.of("аб")).snapshot();

        NodeView a = child(root, 'а');

        assertFalse(a.endWord());
        assertTrue(child(a, 'б').endWord());
    }

    @Test
    void prefix_of_another_name_can_be_end_of_word() {
        NodeView root = MirrorTree.of(List.of("аб", "абв")).snapshot();

        NodeView b = child(child(root, 'а'), 'б');

        assertTrue(b.endWord());
        assertEquals(1, b.children().length);
    }

    @Test
    void normalize_trims_and_lowercases() {
        assertEquals("иванов иван", MirrorTree.normalize("  ИВАНОВ Иван "));
        assertEquals("", MirrorTree.normalize(null));
    }
}