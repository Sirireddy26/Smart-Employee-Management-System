package com.sems.util;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/** Small generic helper for writing report data out to CSV files for the Reports module. */
public final class CSVExporter {

    private CSVExporter() {
    }

    public static void export(String filePath, String[] headers, List<String[]> rows) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(joinRow(headers));
            writer.write("\n");
            for (String[] row : rows) {
                writer.write(joinRow(row));
                writer.write("\n");
            }
        }
    }

    private static String joinRow(String[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            String value = values[i] == null ? "" : values[i];
            if (value.contains(",") || value.contains("\"")) {
                value = "\"" + value.replace("\"", "\"\"") + "\"";
            }
            sb.append(value);
            if (i < values.length - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }
}
