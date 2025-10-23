package net.endofcosmos.sword.util.music;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class LrcParser {
    public static TreeMap<Integer, List<String>> parse(InputStream lrcStream) throws IOException {
        TreeMap<Integer, List<String>> map = new TreeMap<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(lrcStream, StandardCharsets.UTF_8));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.matches("\\[\\d{2}:\\d{2}\\.\\d{1,3}\\].*")) {
                int time = parseTime(line.substring(1, line.indexOf(']')));
                String text = line.substring(line.indexOf(']') + 1).trim();
                if (!text.isEmpty()) {
                    map.computeIfAbsent(time, k -> new ArrayList<>()).add(text);
                }
            }
        }
        return map;
    }

    private static int parseTime(String time) {
        String[] parts = time.split(":");
        int minutes = Integer.parseInt(parts[0]);
        float seconds = Float.parseFloat(parts[1]);
        return Math.round(minutes * 60 * 1000 + seconds * 1000);
    }
}