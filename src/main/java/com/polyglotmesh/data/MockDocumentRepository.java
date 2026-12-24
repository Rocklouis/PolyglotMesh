package com.polyglotmesh.data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

@Repository
public class MockDocumentRepository {

    private final List<Map<String, Object>> documents = List.of(
            createDocument("P101", "Laptop", "Electronics", 55000, 10),
            createDocument("P102", "Smartphone", "Electronics", 25000, 20),
            createDocument("P103", "Desk Chair", "Furniture", 8000, 15),
            createDocument("P104", "Monitor", "Electronics", 18000, 8),
            createDocument("P105", "Notebook", "Stationery", 100, 100)
    );

    public List<Map<String, Object>> findAll() {

        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> document : documents) {
            result.add(new LinkedHashMap<>(document));
        }

        return result;
    }

    private static Map<String, Object> createDocument(
            String id,
            String name,
            String category,
            int price,
            int stock) {

        Map<String, Object> document = new LinkedHashMap<>();

        document.put("id", id);
        document.put("name", name);
        document.put("category", category);
        document.put("price", price);
        document.put("stock", stock);

        return Map.copyOf(document);
    }
}
