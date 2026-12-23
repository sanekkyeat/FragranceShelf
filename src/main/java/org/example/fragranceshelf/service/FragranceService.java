package org.example.fragranceshelf.service;

import org.example.fragranceshelf.model.Fragrance;

import java.util.ArrayList;
import java.util.List;

public class FragranceService {
    private final List<Fragrance> fragrances = new ArrayList<>();

    public FragranceService() {
        loadSampleData();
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
                "Весна / Лето", false, 0.0 // вишлист!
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
}