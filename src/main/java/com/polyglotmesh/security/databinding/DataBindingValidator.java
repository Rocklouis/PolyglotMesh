package com.polyglotmesh.security.databinding;

import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class DataBindingValidator {

    private static final Set<String> RESERVED_KEYWORDS = Set.of(
            "False", "None", "True",
            "and", "as", "assert", "async", "await",
            "break", "class", "continue", "def", "del",
            "elif", "else", "except", "finally", "for",
            "from", "global", "if", "import", "in",
            "is", "lambda", "nonlocal", "not", "or",
            "pass", "raise", "return", "try", "while",
            "with", "yield",
            "case", "catch", "const", "debugger",
            "default", "delete", "do", "enum", "export",
            "extends", "false", "function", "implements",
            "instanceof", "interface", "let", "new",
            "null", "package", "private", "protected",
            "public", "static", "super", "switch",
            "this", "throw", "true", "typeof", "var",
            "void"
    );

    public String validateKey(String key) {

        if (key == null || key.isBlank()) {
            return "Data binding key cannot be empty";
        }

        key = key.trim();

        if (key.length() > 100) {
            return "Data binding key exceeds maximum allowed length";
        }

        if (!key.matches("[a-zA-Z][a-zA-Z0-9_]*")) {
            return "Invalid data binding key format";
        }

        if (RESERVED_KEYWORDS.contains(key)) {
            return "Data binding key cannot be a reserved keyword";
        }

        return null;
    }
}