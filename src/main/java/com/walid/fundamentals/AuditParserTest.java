package com.walid.fundamentals;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class AuditParserTest {

    public static void main(String[] args) {

        testCounting();

        testMalformedLines();

        testNullInput();

        System.out.println("All AuditParser tests passed.");
    }

    private static void testCounting(){

        List<String> lines = Arrays.asList(

                "2026-07-01T10:00Z | CREATE | feature-a",

                "2026-07-01T10:01Z | UPDATE | feature-a",

                "2026-07-01T10:02Z | CREATE | feature-b",

                "2026-07-01T10:03Z | DELETE | feature-c"

        );

        Map<String,Integer> result =
                AuditParser.countActions(lines);

        assertEquals(2,result.get("CREATE"));

        assertEquals(1,result.get("UPDATE"));

        assertEquals(1,result.get("DELETE"));
    }

    private static void testMalformedLines(){

        List<String> lines = Arrays.asList(

                "invalid",

                "2026 | CREATE",

                "2026 | UPDATE | feature | extra"

        );

        Map<String,Integer> result =
                AuditParser.countActions(lines);

        assertTrue(
                result.isEmpty(),
                "Malformed lines ignored"
        );
    }

    private static void testNullInput(){

        Map<String,Integer> result =
                AuditParser.countActions(null);

        assertTrue(
                result.isEmpty(),
                "Null input"
        );
    }

    private static void assertEquals(
            int expected,
            Integer actual){

        if(actual == null || expected != actual){

            throw new AssertionError(
                    "Expected "
                            + expected
                            + " but got "
                            + actual
            );
        }
    }

    private static void assertTrue(
            boolean condition,
            String message){

        if(!condition){
            throw new AssertionError(message);
        }
    }

}