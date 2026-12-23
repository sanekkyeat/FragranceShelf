package org.example.fragranceshelf.model;

import java.util.List;

public class Fragrance {
    private String name;            // Название, например: "Toy Boy"
    private String brand;           // Бренд, например: "Moschino"
    private String concentration;   // EDP, EDT, Parfum, Extrait
    private List<String> topNotes;    // Верхние ноты
    private List<String> middleNotes; // Ноты сердца
    private List<String> baseNotes;   // Базовые ноты
    private List<String> accords;     // Главные аккорды (древесный, пряный, свежий...)
    private String season;          // Зима / Осень / Весна / Лето / Универсальный
    private boolean owned;          // true = на моей полке, false = в вишлисте (будущий)
    private double rating;          // Твоя личная оценка (0.0 - 10.0)
    private String imagePath;       // Путь к фото флакона (пока можно оставлять null/пустым)

    public Fragrance(String name, String brand, String concentration,
                     List<String> topNotes, List<String> middleNotes, List<String> baseNotes,
                     List<String> accords, String season, boolean owned, double rating) {
        this.name = name;
        this.brand = brand;
        this.concentration = concentration;
        this.topNotes = topNotes;
        this.middleNotes = middleNotes;
        this.baseNotes = baseNotes;
        this.accords = accords;
        this.season = season;
        this.owned = owned;
        this.rating = rating;
    }

    // Геттеры и сеттеры
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getConcentration() { return concentration; }
    public void setConcentration(String concentration) { this.concentration = concentration; }

    public List<String> getTopNotes() { return topNotes; }
    public void setTopNotes(List<String> topNotes) { this.topNotes = topNotes; }

    public List<String> getMiddleNotes() { return middleNotes; }
    public void setMiddleNotes(List<String> middleNotes) { this.middleNotes = middleNotes; }

    public List<String> getBaseNotes() { return baseNotes; }
    public void setBaseNotes(List<String> baseNotes) { this.baseNotes = baseNotes; }

    public List<String> getAccords() { return accords; }
    public void setAccords(List<String> accords) { this.accords = accords; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public boolean isOwned() { return owned; }
    public void setOwned(boolean owned) { this.owned = owned; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    @Override
    public String toString() {
        return brand + " — " + name + " (" + concentration + ")";
    }
}