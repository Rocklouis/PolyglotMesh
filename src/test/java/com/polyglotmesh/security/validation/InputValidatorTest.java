
package com.polyglotmesh.security.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class InputValidatorTest {

    private final InputValidator validator = new InputValidator();

    @Test
    void shouldRejectEmptyLanguage() {
        assertEquals(
                "Language cannot be empty",
                validator.validate("", "print('Hello')")
        );
    }

    @Test
    void shouldRejectEmptyCode() {
        assertEquals(
                "Code cannot be empty",
                validator.validate("python", "")
        );
    }

    @Test
    void shouldRejectUnsupportedLanguage() {
        assertEquals(
                "Unsupported language: ruby",
                validator.validate("ruby", "puts 1")
        );
    }

    @Test
    void shouldAcceptValidPythonCode() {
        assertNull(validator.validate("python", "print('Hello')"));
    }

    @Test
    void shouldAcceptValidJavaScriptCode() {
        assertNull(validator.validate("javascript", "console.log('Hello')"));
    }

    @Test
    void shouldAcceptValidJavaCode() {
        assertNull(
                validator.validate(
                        "java",
                        "public class Main { public static void main(String[] args) {} }"
                )
        );
    }

    @Test
    void shouldRejectCodeExceedingMaximumLength() {
        String code = "a".repeat(20001);

        assertEquals(
                "Code exceeds maximum allowed length",
                validator.validate("python", code)
        );
    }

    @Test
    void shouldRejectNullLanguage() {
        assertEquals(
                "Language cannot be empty",
                validator.validate(null, "print('Hello')")
        );
    }

    @Test
    void shouldRejectNullCode() {
        assertEquals(
                "Code cannot be empty",
                validator.validate("python", null)
        );
    }
}
