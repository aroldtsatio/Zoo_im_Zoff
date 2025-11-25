package assets;

import java.util.*;

public class GameRules {

    private static final Map<String, List<String>> beats = new HashMap<>();

    static {
        beats.put("Maus", List.of("Elefant"));
        beats.put("Eisbaer", List.of("Maus"));
        beats.put("Nashorn", List.of("Eisbaer"));
        beats.put("Fuchs", List.of("Igel"));
        beats.put("Igel", List.of());
        beats.put("Loewe", List.of("Nashorn", "Eisbaer", "Maus", "Elefant"));

    }

    public static boolean canBeat(String played, String current) {
        if (played.equals(current)) return false;
        List<String> canBeat = beats.getOrDefault(played, List.of());
        return canBeat.contains(current);
    }
}

