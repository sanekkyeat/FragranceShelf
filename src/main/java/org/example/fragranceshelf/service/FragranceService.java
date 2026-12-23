package org.example.fragranceshelf.service;

import org.example.fragranceshelf.model.Fragrance;
import org.example.fragranceshelf.util.CsvFragranceLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class FragranceService {
    private final List<Fragrance> fragrances = new ArrayList<>();
    private final List<Fragrance> catalog;

    public FragranceService() {
        loadSampleData();
        // Загружаем всю базу из CSV (путь от корня resources)
        this.catalog = CsvFragranceLoader.loadCatalog("/data/fra_cleaned.csv");
        System.out.println("Загружено ароматов из каталога: " + catalog.size());
    }

    private void loadSampleData() {
        fragrances.add(new Fragrance(
                "Toy Boy", "Moschino", "EDP",
                List.of("Розовый перец", "Груша", "Мускатный орех"),
                List.of("Роза", "Гвоздика", "Магнолия"),
                List.of("Ветивер", "Сандал", "Амбра"),
                List.of("Пряный", "Розовый", "Древесный"),
                "Осень / Весна", true, 9.0
        ));

        fragrances.add(new Fragrance(
                "Encre Noire Sport", "Lalique", "EDT",
                List.of("Грейпфрут", "Бергамот", "Мускатный орех"),
                List.of("Кипарис", "Лаванда", "Водные ноты"),
                List.of("Ветивер", "Кашмирское дерево", "Мускус"),
                List.of("Древесный", "Фужерный", "Свежий"),
                "Весна / Лето", true, 8.5
        ));

        fragrances.add(new Fragrance(
                "Stronger With You Intensely", "Emporio Armani", "EDP",
                List.of("Розовый перец", "Можжевельник", "Фиалка"),
                List.of("Ириска", "Корица", "Лаванда"),
                List.of("Ваниль", "Бобы тонка", "Амбра"),
                List.of("Сладкий", "Ванильный", "Пряный"),
                "Зима / Осень", true, 9.5
        ));

        fragrances.add(new Fragrance(
                "Homme Marine", "Kenzo", "EDT",
                List.of("Морские ноты"),
                List.of("Иланг-иланг"),
                List.of("Сандал", "Мускус"),
                List.of("Морской", "Свежий", "Древесный"),
                "Весна / Лето", false, 0.0
        ));
    }

    public List<Fragrance> getOwned() {
        return fragrances.stream().filter(Fragrance::isOwned).toList();
    }

    public List<Fragrance> getWishlist() {
        return fragrances.stream().filter(f -> !f.isOwned()).toList();
    }

    public void addFragrance(Fragrance fragrance) {
        fragrances.add(fragrance);
    }

    public List<Fragrance> getCatalog() {
        return catalog;
    }

    public List<Fragrance> searchCatalog(String query, int limit) {
        if (query == null || query.isBlank()) {
            return catalog.stream().limit(limit).toList();
        }
        String q = query.toLowerCase().trim();
        return catalog.stream()
                .filter(f -> f.getName().toLowerCase().contains(q)
                        || f.getBrand().toLowerCase().contains(q)
                        || f.getAccords().stream().anyMatch(a -> a.toLowerCase().contains(q))
                        || f.getTopNotes().stream().anyMatch(n -> n.toLowerCase().contains(q))
                        || f.getMiddleNotes().stream().anyMatch(n -> n.toLowerCase().contains(q))
                        || f.getBaseNotes().stream().anyMatch(n -> n.toLowerCase().contains(q)))
                .limit(limit)
                .toList();
    }
    public void removeFragrance(Fragrance fragrance) {
        fragrances.remove(fragrance);
    }

    public void moveToShelf(Fragrance fragrance) {
        fragrance.setOwned(true);
    }
    public List<Fragrance> findSimilar(Fragrance target, int limit) {
        if (target == null) return List.of();

        Set<String> targetAccords = target.getAccords().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        Set<String> targetNotes = new HashSet<>();
        target.getTopNotes().forEach(n -> targetNotes.add(n.toLowerCase()));
        target.getMiddleNotes().forEach(n -> targetNotes.add(n.toLowerCase()));
        target.getBaseNotes().forEach(n -> targetNotes.add(n.toLowerCase()));

        return catalog.stream()
                // Исключаем сам этот же аромат
                .filter(f -> !(f.getName().equalsIgnoreCase(target.getName())
                        && f.getBrand().equalsIgnoreCase(target.getBrand())))
                .map(f -> Map.entry(f, calculateSimilarityScore(f, targetAccords, targetNotes)))
                .filter(entry -> entry.getValue() > 0)
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();
    }

    private double calculateSimilarityScore(Fragrance candidate, Set<String> targetAccords, Set<String> targetNotes) {
        double score = 0.0;

        // Аккорды дают наибольший вес (задают характер аромата)
        for (String accord : candidate.getAccords()) {
            if (targetAccords.contains(accord.toLowerCase())) {
                score += 3.0;
            }
        }

        // Ноты сердца и базы весят чуть больше верхних
        for (String note : candidate.getTopNotes()) {
            if (targetNotes.contains(note.toLowerCase())) score += 1.0;
        }
        for (String note : candidate.getMiddleNotes()) {
            if (targetNotes.contains(note.toLowerCase())) score += 1.5;
        }
        for (String note : candidate.getBaseNotes()) {
            if (targetNotes.contains(note.toLowerCase())) score += 1.5;
        }

        return score;
    }
}