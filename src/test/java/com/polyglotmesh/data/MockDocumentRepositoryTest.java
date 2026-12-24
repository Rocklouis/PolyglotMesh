package com.polyglotmesh.data;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MockDocumentRepositoryTest {

    private final MockDocumentRepository repository =
            new MockDocumentRepository();

    @Test
    void shouldReturnFiveDocuments() {

        List<Map<String, Object>> documents = repository.findAll();

        assertEquals(5, documents.size());
        assertEquals("P101", documents.get(0).get("id"));
        assertEquals("Laptop", documents.get(0).get("name"));
    }

    @Test
    void shouldReturnIndependentCopiesOfDocuments() {

        List<Map<String, Object>> firstResult = repository.findAll();

        firstResult.get(0).put("name", "Modified Laptop");

        List<Map<String, Object>> secondResult = repository.findAll();

        assertEquals(
                "Laptop",
                secondResult.get(0).get("name")
        );
    }

    @Test
    void shouldReturnAllExpectedDocumentFields() {

        Map<String, Object> document = repository.findAll().get(0);

        assertTrue(document.keySet().containsAll(
                List.of("id", "name", "category", "price", "stock")
        ));

        assertEquals(55000, document.get("price"));
        assertEquals(10, document.get("stock"));
    }
}