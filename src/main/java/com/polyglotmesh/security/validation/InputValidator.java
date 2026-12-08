
package com.polyglotmesh.security.validation;

import org.springframework.stereotype.Component;

@Component
public class InputValidator {

    private static final int MAX_CODE_LENGTH = 20000;

    public String validate(String language, String code) {

        if (language == null || language.isBlank()) {
            return "Language cannot be empty";
        }

        if (code == null || code.isBlank()) {
            return "Code cannot be empty";
        }

        String lang = language.trim().toLowerCase();

        if (!lang.equals("python") &&
            !lang.equals("py") &&
            !lang.equals("javascript") &&
            !lang.equals("js") &&
            !lang.equals("java")) {

            return "Unsupported language: " + language;
        }

        if (code.length() > MAX_CODE_LENGTH) {
            return "Code exceeds maximum allowed length";
        }

        return null;
    }
}
