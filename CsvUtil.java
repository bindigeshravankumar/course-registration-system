package com.crs.utility;

import java.util.ArrayList;
import java.util.List;

/** Reads and writes one line of a CSV file. Every value is wrapped in quotes. */
public final class CsvUtil {
    private CsvUtil() { }

    public static String join(String... values) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) line.append(',');
            // a quote inside a value is written twice
            line.append('"').append(values[i].replace("\"", "\"\"")).append('"');
        }
        return line.toString();
    }

    public static List<String> split(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch != '"') {
                    current.append(ch);
                } else if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = false;
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        values.add(current.toString());
        return values;
    }
}
