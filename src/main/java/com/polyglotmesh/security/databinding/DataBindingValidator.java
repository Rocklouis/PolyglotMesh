package com.polyglotmesh.security.databinding;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class DataBindingValidator {

    private static final Set<String> RESERVED_KEYWORDS =
            new HashSet<>(List.of(
                    // Java
                    "abstract", "assert", "boolean", "break", "byte",
                    "case", "catch", "char", "class", "const",
                    "continue", "default", "do", "double", "else",
                    "enum", "extends", "final", "finally", "float",
                    "for", "goto", "if", "implements", "import",
                    "instanceof", "int", "interface", "long", "native",
                    "new", "package", "private", "protected", "public",
                    "return", "short", "static", "strictfp", "super",
                    "switch", "synchronized", "this", "throw", "throws",
                    "transient", "try", "void", "volatile", "while",
                    "var", "record", "sealed", "permits", "yield",

                    // Python
                    "False", "None", "True", "and", "as", "async",
                    "await", "def", "del", "elif", "except", "exec",
                    "finally", "from", "global", "in", "is", "lambda",
                    "nonlocal", "not", "or", "pass", "raise", "with",
                    "yield", "match",

                    // JavaScript
                    "arguments", "break", "case", "catch", "class",
                    "const", "continue", "debugger", "delete", "do",
                    "else", "export", "extends", "finally", "for",
                    "function", "let", "return", "super", "switch",
                    "this", "throw", "try", "typeof", "var", "void",
                    "while", "with", "enum", "implements",
                    "interface", "package", "private", "protected",
                    "public", "static", "null", "true", "false"
            ));

    public String validateKey(String key) {

        if (key == null || key.isBlank()) {
            return "Data binding key cannot be empty";
        }

        String normalizedKey = key.trim();

        if (normalizedKey.length() > 100) {
            return "Data binding key exceeds maximum allowed length";
        }

        if (!normalizedKey.matches("[a-zA-Z][a-zA-Z0-9_]*")) {
            return "Invalid data binding key format";
        }

        boolean reserved = RESERVED_KEYWORDS.stream()
                .anyMatch(keyword ->
                        keyword.equalsIgnoreCase(normalizedKey)
                );

        if (reserved) {
            return "Data binding key cannot be a reserved keyword";
        }

        return null;
    }
}