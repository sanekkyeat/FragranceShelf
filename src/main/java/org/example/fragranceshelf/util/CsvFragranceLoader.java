package org.example.fragranceshelf.util;

import org.example.fragranceshelf.model.Fragrance;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CsvFragranceLoader {

    public static List<Fragrance> loadCatalog(String resourcePath) {
        List<Fragrance> catalog = new ArrayList<>();

        InputStream is = CsvFragranceLoader.class.getResourceAsStream(resourcePath);
        if (is == null) {
            System.err.println("Не найден файл датасета: " + resourcePath);
            return catalog;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            // Пропускаем первую строку (заголовки)
            String line = reader.readLine();

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                // Разделяем по ';' с сохранением пустых колонок
                String[] cols = line.split(";", -1);
                if (cols.length < 11) continue;

                String name = formatSlug(cols[1]);
                String brand = formatSlug(cols[2]);
                String gender = cols[4].trim();
                double rating = parseRating(cols[5]);

                List<String> topNotes = parseNotes(cols[8]);
                List<String> middleNotes = parseNotes(cols[9]);
                List<String> baseNotes = parseNotes(cols[10]);

                // Собираем главные аккорды (колонки 13..17, если есть)
                List<String> accords = new ArrayList<>();
                for (int i = 13; i < Math.min(cols.length, 18); i++) {
                    String accord = cols[i].trim();
                    if (!accord.isEmpty()) {
                        accords.add(formatSlug(accord));
                    }
                }

                // Для каталога owned = false, а в поле season пока положим пол/год для удобства
                String meta = cols[7].trim().isEmpty() ? gender : gender + " • " + cols[7].trim();

                catalog.add(new Fragrance(
                        name,
                        brand,
                        "EDP", // в датасете нет отдельной колонки концентрации
                        topNotes,
                        middleNotes,
                        baseNotes,
                        accords,
                        meta,
                        false,
                        rating
                ));
            }
        } catch (Exception e) {
            System.err.println("Ошибка при чтении CSV: " + e.getMessage());
        }

        return catalog;
    }

    private static String formatSlug(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String[] words = raw.trim().replace("-", " ").split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) {
                sb.append(Character.toUpperCase(w.charAt(0)))
                        .append(w.substring(1))
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }

    private static double parseRating(String raw) {
        if (raw == null || raw.isBlank()) return 0.0;
        try {
            return Double.parseDouble(raw.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private static List<String> parseNotes(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(CsvFragranceLoader::formatSlug)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}