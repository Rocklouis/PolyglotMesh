package com.polyglotmesh.security.databinding;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
class DataBindingValidatorTest {

    private final DataBindingValidator validator =
            new DataBindingValidator();

    @Test
    void shouldRejectEmptyKey() {
        assertNotNull(validator.validateKey(""));
    }

    @Test
    void shouldRejectNullKey() {
        assertNotNull(validator.validateKey(null));
    }

    @Test
    void shouldRejectWhitespaceOnlyKey() {
        assertNotNull(validator.validateKey("   "));
    }

    @Test
    void shouldAcceptValidKey() {
        assertNull(validator.validateKey("studentData"));
    }

    @Test
    void shouldAcceptKeyWithSurroundingWhitespace() {
        assertNull(validator.validateKey(" studentData "));
    }

    @Test
    void shouldRejectKeyStartingWithNumber() {
        assertNotNull(validator.validateKey("123data"));
    }

    @Test
    void shouldRejectSpecialCharacters() {
        assertNotNull(validator.validateKey("student-data"));
    }

    @Test
    void shouldAcceptKeyExactly100CharactersLong() {
        String key = "a".repeat(100);
        assertNull(validator.validateKey(key));
    }

    @Test
    void shouldRejectKeyLongerThan100Characters() {
        String key = "a".repeat(101);
        assertNotNull(validator.validateKey(key));
    }

    @Test
    void shouldRejectJavaReservedKeyword() {
        assertNotNull(validator.validateKey("volatile"));
    }

    @Test
    void shouldRejectPythonReservedKeyword() {
        assertNotNull(validator.validateKey("async"));
    }

    @Test
    void shouldRejectJavaScriptReservedKeyword() {
        assertNotNull(validator.validateKey("function"));
    }

    @Test
    void shouldRejectReservedKeywordsRegardlessOfCase() {
        assertNotNull(validator.validateKey("Class"));
        assertNotNull(validator.validateKey("FUNCTION"));
        assertNotNull(validator.validateKey("ASYNC"));
    }
}
