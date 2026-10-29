package org.example.structure;


import org.example.io.JsonContactSerializer;
import org.example.model.Contact;
import org.example.structure.Tree;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class TreeFromFixtureTest {

    private Tree tree;

    @BeforeEach
    void loadFixture() throws IOException {
        tree = new Tree();
        new JsonContactSerializer().load(TestFiles.resource("/contacts-sample.json")).fillBook(tree);
    }

    @Test
    void size_equals_number_of_contacts_in_file() {
        assertEquals(3, tree.size());
    }

    @Test
    void find_ignores_case_and_returns_contact() {
        assertEquals(TestData.sample()[0], tree.findByName("ИВАНОВ иван"));
    }

    @Test
    void find_returns_null_for_unknown_name() {
        assertNull(tree.findByName("Несуществующий"));
    }

    @Test
    void autocomplete_returns_contacts_with_prefix() {
        assertEquals(1, tree.autocomplete("Иванов").length);
    }

    @Test
    void autocomplete_with_empty_prefix_returns_everything() {
        assertEquals(3, tree.autocomplete("").length);
    }

    @Test
    void count_by_prefix_counts_subtree() {
        assertEquals(1, tree.countByPrefix("Петров"));
    }

    @Test
    void count_by_prefix_is_zero_for_unknown_prefix() {
        assertEquals(0, tree.countByPrefix("Яя"));
    }

    @Test
    void remove_deletes_contact() {
        assertTrue(tree.removeByName("Иванов Иван"));

        assertNull(tree.findByName("Иванов Иван"));
        assertEquals(2, tree.size());
    }

    @Test
    void remove_unknown_name_returns_false() {
        assertFalse(tree.removeByName("Никто"));
        assertEquals(3, tree.size());
    }

    @Test
    void add_with_same_name_overwrites_contact() {
        Contact updated = new Contact("иванов иван", "000", "x@y.z", "Другая");

        tree.add(updated);

        assertEquals(3, tree.size());
        assertSame(updated, tree.findByName("Иванов Иван"));
    }

    @Test
    void import_replaces_previous_content() throws IOException {
        tree.add(new Contact("Лишний", "1", "a@b.c", "X"));

        new JsonContactSerializer().load(TestFiles.resource("/contacts-sample.json")).fillBook(tree);

        assertNull(tree.findByName("Лишний"));
        assertEquals(3, tree.size());
    }
}