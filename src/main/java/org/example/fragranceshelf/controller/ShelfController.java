package org.example.fragranceshelf.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.example.fragranceshelf.model.Fragrance;
import org.example.fragranceshelf.service.FragranceService;

import java.util.Arrays;
import java.util.List;

public class ShelfController {
    private final FragranceService service = new FragranceService();
    private final FlowPane cardsPane = new FlowPane(16, 16);
    private final Button ownedBtn = new Button("Моя полка");
    private final Button wishlistBtn = new Button("Вишлист");
    private boolean showingOwned = true;

    public Parent createView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #121212;");

        // Заголовок и кнопка добавления в одной строке
        Label title = new Label("FragranceShelf");
        title.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 22px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("+ Добавить аромат");
        addBtn.setStyle(
                "-fx-background-color: #E0A96D;" +
                        "-fx-text-fill: #121212;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8 16;" +
                        "-fx-cursor: hand;"
        );
        addBtn.setOnAction(e -> showAddDialog());

        HBox topRow = new HBox(12, title, spacer, addBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);

        // Вкладки
        HBox tabs = new HBox(10, ownedBtn, wishlistBtn);
        tabs.setAlignment(Pos.CENTER_LEFT);

        ownedBtn.setOnAction(e -> {
            showingOwned = true;
            showFragrances(service.getOwned(), true);
        });
        wishlistBtn.setOnAction(e -> {
            showingOwned = false;
            showFragrances(service.getWishlist(), false);
        });

        VBox header = new VBox(12, topRow, tabs);
        header.setPadding(new Insets(20, 24, 16, 24));
        header.setStyle("-fx-background-color: #1A1A1A; -fx-border-color: #2A2A2A; -fx-border-width: 0 0 1 0;");

        // Полка с карточками
        cardsPane.setPadding(new Insets(24));
        cardsPane.setStyle("-fx-background-color: #121212;");

        ScrollPane scrollPane = new ScrollPane(cardsPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #121212; -fx-background-color: transparent;");

        root.setTop(header);
        root.setCenter(scrollPane);

        showFragrances(service.getOwned(), true);
        return root;
    }

    private void showAddDialog() {
        Dialog<Fragrance> dialog = new Dialog<>();
        dialog.setTitle("Новый аромат");
        dialog.setHeaderText("Добавь флакон на полку или в вишлист");

        ButtonType saveButtonType = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField brandField = new TextField();
        brandField.setPromptText("Например: Dior");

        TextField nameField = new TextField();
        nameField.setPromptText("Например: Homme Intense");

        ComboBox<String> concentrationBox = new ComboBox<>();
        concentrationBox.getItems().addAll("EDT", "EDP", "Parfum", "Extrait");
        concentrationBox.setValue("EDP");

        TextField seasonField = new TextField();
        seasonField.setPromptText("Осень / Зима");

        TextField topNotesField = new TextField();
        topNotesField.setPromptText("Лаванда, Бергамот");

        TextField middleNotesField = new TextField();
        middleNotesField.setPromptText("Ирис, Амбретта");

        TextField baseNotesField = new TextField();
        baseNotesField.setPromptText("Ветивер, Кедр");

        TextField accordsField = new TextField();
        accordsField.setPromptText("Пудровый, Древесный, Ирисовый");

        TextField ratingField = new TextField("0.0");

        CheckBox ownedCheck = new CheckBox("Уже в моей коллекции (на полке)");
        ownedCheck.setSelected(showingOwned);

        grid.addRow(0, new Label("Бренд:"), brandField);
        grid.addRow(1, new Label("Название:"), nameField);
        grid.addRow(2, new Label("Концентрация:"), concentrationBox);
        grid.addRow(3, new Label("Сезон:"), seasonField);
        grid.addRow(4, new Label("Верхние ноты:"), topNotesField);
        grid.addRow(5, new Label("Ноты сердца:"), middleNotesField);
        grid.addRow(6, new Label("Базовые ноты:"), baseNotesField);
        grid.addRow(7, new Label("Аккорды:"), accordsField);
        grid.addRow(8, new Label("Оценка (0-10):"), ratingField);
        grid.add(ownedCheck, 1, 9);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String brand = brandField.getText().trim();
                String name = nameField.getText().trim();
                if (brand.isEmpty() || name.isEmpty()) {
                    return null;
                }

                double rating = 0.0;
                try {
                    rating = Double.parseDouble(ratingField.getText().trim().replace(",", "."));
                } catch (NumberFormatException ignored) {}

                return new Fragrance(
                        name,
                        brand,
                        concentrationBox.getValue(),
                        parseList(topNotesField.getText()),
                        parseList(middleNotesField.getText()),
                        parseList(baseNotesField.getText()),
                        parseList(accordsField.getText()),
                        seasonField.getText().trim().isEmpty() ? "Универсальный" : seasonField.getText().trim(),
                        ownedCheck.isSelected(),
                        rating
                );
            }
            return null;
        });

        dialog.showAndWait().ifPresent(newFragrance -> {
            service.addFragrance(newFragrance);
            showingOwned = newFragrance.isOwned();
            showFragrances(showingOwned ? service.getOwned() : service.getWishlist(), showingOwned);
        });
    }

    private List<String> parseList(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private void showFragrances(List<Fragrance> list, boolean isOwnedTab) {
        String activeStyle = "-fx-background-color: #E0A96D; -fx-text-fill: #121212; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16;";
        String inactiveStyle = "-fx-background-color: #2A2A2A; -fx-text-fill: #CCCCCC; -fx-background-radius: 8; -fx-padding: 8 16;";

        ownedBtn.setStyle(isOwnedTab ? activeStyle : inactiveStyle);
        wishlistBtn.setStyle(isOwnedTab ? inactiveStyle : activeStyle);

        cardsPane.getChildren().clear();
        for (Fragrance f : list) {
            cardsPane.getChildren().add(createCard(f));
        }
    }

    private VBox createCard(Fragrance f) {
        VBox card = new VBox(8);
        card.setPrefWidth(220);
        card.setPadding(new Insets(16));
        card.setStyle(
                "-fx-background-color: #1E1E1E;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #2E2E2E;" +
                        "-fx-border-radius: 12;"
        );

        Label brand = new Label(f.getBrand().toUpperCase());
        brand.setStyle("-fx-text-fill: #E0A96D; -fx-font-size: 11px; -fx-font-weight: bold;");

        Label name = new Label(f.getName());
        name.setWrapText(true);
        name.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label info = new Label(f.getConcentration() + " • " + f.getSeason());
        info.setStyle("-fx-text-fill: #AAAAAA; -fx-font-size: 12px;");

        Label accords = new Label(String.join(" · ", f.getAccords()));
        accords.setWrapText(true);
        accords.setStyle("-fx-text-fill: #888888; -fx-font-size: 12px;");

        card.getChildren().addAll(brand, name, info, accords);

        if (f.isOwned() && f.getRating() > 0) {
            Label rating = new Label("★ " + f.getRating() + " / 10");
            rating.setStyle("-fx-text-fill: #FFD166; -fx-font-size: 12px; -fx-font-weight: bold;");
            card.getChildren().add(rating);
        }

        return card;
    }
}