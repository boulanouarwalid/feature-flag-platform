package com.walid.fundamentals;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuditParserTest {

    @Test
    void countsActionsCorrectly() {
        List<String> lines = Arrays.asList(
                "2026-07-01T10:00Z | CREATE | feature-a",
                "2026-07-01T10:01Z | UPDATE | feature-a",
                "2026-07-01T10:02Z | CREATE | feature-b",
                "2026-07-01T10:03Z | DELETE | feature-c"
        );

        Map<String, Integer> result = AuditParser.countActions(lines);

        assertEquals(2, result.get("CREATE"));
        assertEquals(1, result.get("UPDATE"));
        assertEquals(1, result.get("DELETE"));
    }

    @Test
    void malformedLinesAreIgnored() {
        List<String> lines = Arrays.asList(
                "invalid",
                "2026 | CREATE",
                "2026 | UPDATE | feature | extra"
        );

        Map<String, Integer> result = AuditParser.countActions(lines);

        assertTrue(result.isEmpty());
    }

    @Test
    void nullInputReturnsEmptyMap() {
        Map<String, Integer> result = AuditParser.countActions(null);

        assertTrue(result.isEmpty());
    }

    @Test
    void emptyListReturnsEmptyMap() {
        Map<String, Integer> result = AuditParser.countActions(Collections.emptyList());

        assertTrue(result.isEmpty());
    }

    @Test
    void nullLinesInListAreIgnored() {
        List<String> lines = Arrays.asList(
                "2026-07-01T10:00Z | CREATE | feature-a",
                null,
                "2026-07-01T10:01Z | UPDATE | feature-b"
        );

        Map<String, Integer> result = AuditParser.countActions(lines);

        assertEquals(1, result.get("CREATE"));
        assertEquals(1, result.get("UPDATE"));
    }

    @Test
    void trimsWhitespaceAroundAction() {
        List<String> lines = Arrays.asList(
                "2026-07-01T10:00Z |  CREATE  | feature-a"
        );

        Map<String, Integer> result = AuditParser.countActions(lines);

        assertEquals(1, result.get("CREATE"));
    }

    @Test
    void handlesDuplicateActions() {
        List<String> lines = Arrays.asList(
                "2026-07-01T10:00Z | CREATE | feature-a",
                "2026-07-01T10:01Z | CREATE | feature-b",
                "2026-07-01T10:02Z | CREATE | feature-c"
        );

        Map<String, Integer> result = AuditParser.countActions(lines);

        assertEquals(3, result.get("CREATE"));
    }
}
