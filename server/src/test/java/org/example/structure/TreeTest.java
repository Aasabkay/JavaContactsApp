package org.example.structure;

import org.example.model.Contact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class    TreeTest {
    private Tree tree;

    @BeforeEach
    void setUp() {
        tree = new Tree();
    }

    private static Contact contact(String name) {
        return new Contact(name, "", "", "");
    }

    @Test
    void addedContactFoundByName() {
        Contact anna = contact("Анна");
        tree.add(anna);

        assertSame(anna, tree.findByName("Анна"));
    }
    @Test
    void searchIgnoresCaseAndSpaces() {
        Contact anna = contact("Анна");
        tree.add(anna);

        assertSame(anna, tree.findByName("  аННа "));
    }

    @Test
    void findReturnsNullForMissingName() {
        assertNull(tree.findByName("Анна"));
    }

    @Test
    void prefixIsNotFoundAsName() {
        Contact anna = contact("Анна");
        tree.add(anna);
        assertNull(tree.findByName("Ан"));
    }

    @Test
    void doubleInsertion(){
        Contact first = contact("Анна");
        Contact second = contact("Анна");
        tree.add(first);
        tree.add(second);

        assertEquals(1, tree.size());
        assertSame(second, tree.findByName("Анна"));
    }

    @Test
    void removedContactIsNotFound() {
        Contact anna = contact("Анна");
        tree.add(anna);

        boolean remove = tree.removeByName("Анна");

        assertTrue(remove);
        assertNull(tree.findByName("Анна"));
        assertEquals(0, tree.size());
    }

    @Test
    void deleteWordWithExistingPrefix() {
        Contact anna = contact("Анна");
        Contact anya = contact("Аня");
        tree.add(anna);
        tree.add(anya);

        assertEquals(2, tree.size());
        tree.removeByName("Аня");
        assertEquals(1, tree.size());
        assertNull(tree.findByName("Аня"));
        assertSame(anna, tree.findByName("Анна"));
    }

    @Test
    void deletingUnexistingValueReturnsFalse() {
        assertFalse(tree.removeByName("Аня"));
    }

    @Test
    void checkCountByPrefixWithExistingValues() {
        Contact anna = contact("Анна");
        Contact anya = contact("Аня");
        Contact maks = contact("Макс");
        tree.add(anna);
        tree.add(anya);
        tree.add(maks);

        assertEquals(2, tree.countByPrefix("Ан"));
    }

    @Test
    void checkCountByPrefixWithEmptyValues() {
        Contact anna = contact("Анна");
        Contact anya = contact("Аня");
        Contact maks = contact("Макс");
        tree.add(anna);
        tree.add(anya);
        tree.add(maks);

        assertEquals(0, tree.countByPrefix("Са"));
    }

    @Test
    void emptyPrefixReturnsAllContacts() {
        Contact anna = contact("Анна");
        Contact anya = contact("Аня");
        Contact maks = contact("Макс");
        tree.add(anna);
        tree.add(anya);
        tree.add(maks);

        assertEquals(3, tree.countByPrefix(""));
    }

    @Test
    void checkAutocompleteWithExistingValues() {
        Contact anna = contact("Анна");
        Contact anya = contact("Аня");
        Contact maks = contact("Макс");
        tree.add(anna);
        tree.add(anya);
        tree.add(maks);

        assertArrayEquals(new Contact[]{anna, anya}, tree.autocomplete("ан"));
    }

    @Test
    void checkAutocompleteWithEmptyValues() {
        Contact anna = contact("Анна");
        Contact anya = contact("Аня");
        Contact maks = contact("Макс");
        tree.add(anna);
        tree.add(anya);
        tree.add(maks);

        Contact[] contacts = tree.autocomplete("Са");

        assertEquals(0, contacts.length);
    }

    @Test
    void failedSearchRemembersPathUpToMissingLetter() {
        tree.add(contact("Анна"));

        tree.findByName("Анка");

        assertEquals("ан", tree.getLastPath());
    }

    @Test
    void successfulSearchRemembersWholeNormalizedName() {
        tree.add(contact("Анна"));

        tree.findByName("Анна");

        assertEquals("анна", tree.getLastPath());
    }

    @Test
    void insertionRemembersWholeName() {
        tree.add(contact("Анна"));

        tree.add(contact("Макс"));

        assertEquals("макс", tree.getLastPath());
    }

    @Test
    void snapshotOfEmptyTreeIsRootWithoutChildren() {
        NodeView root = tree.snapshot();

        assertEquals("", root.letter());
        assertEquals(0, root.children().length);
    }

    @Test
    void snapshotHasChildForFirstLetter() {
        tree.add(contact("Аня"));

        NodeView root = tree.snapshot();

        assertEquals(1, root.children().length);
        assertEquals("а", root.children()[0].letter());
    }

    @Test
    void snapshotKeepsPathsAndEndWordMarks() {
        tree.add(contact("Анна"));
        tree.add(contact("Аня"));

        NodeView an = tree.snapshot().children()[0].children()[0];
        NodeView ya = an.children()[1];

        assertEquals("ан", an.path());
        assertFalse(an.endWord());
        assertEquals("аня", ya.path());
        assertTrue(ya.endWord());
    }

    @Test
    void snapshotDoesNotChangeAfterTreeChanges() {
        tree.add(contact("Аня"));
        NodeView before = tree.snapshot();

        tree.add(contact("Макс"));

        assertEquals(1, before.children().length);
    }
}
