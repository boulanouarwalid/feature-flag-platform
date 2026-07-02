package com.walid.fundamentals;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class AuditParser {

    private AuditParser() {
    }

    /**
     * Counts audit actions.
     * Expected format:
     * timestamp | ACTION | entity
     * Malformed lines are ignored.
     */
    public static Map<String,Integer> countActions(
            List<String> lines){

        Map<String,Integer> counts =
                new HashMap<>();

        if(lines == null)
            return counts;

        for(String line : lines){
            if(line == null)
                continue;
            String[] parts = line.split("\\|");
            if(parts.length != 3)
                continue;
            String action = parts[1].trim();
            counts.put(
                    action,
                    counts.getOrDefault(action,0)+1
            );
        }
        return counts;
    }
}