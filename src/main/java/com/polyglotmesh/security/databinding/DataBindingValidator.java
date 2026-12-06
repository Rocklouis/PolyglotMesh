package com.polyglotmesh.security.databinding;

import org.springframework.stereotype.Component;

@Component
public class DataBindingValidator {

    public String validateKey(String key) {

        if (key == null || key.isBlank()) {
            return "Data binding key cannot be empty";
        }

        if (key.length() > 100) {
            return "Data binding key exceeds maximum allowed length";
        }

        if (!key.matches("[a-zA-Z][a-zA-Z0-9_]*")) {
            return "Invalid data binding key format";
        }

        return null;
    }
}