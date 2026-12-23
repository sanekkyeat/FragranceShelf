package org.example.fragranceshelf.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import org.example.fragranceshelf.model.Fragrance;
import org.example.fragranceshelf.service.FragranceService;

import java.util.List;

public class ShelfController {
    private final FragranceService service = new FragranceService();
    private final FlowPane cardsPane = new FlowPane(16, 16);
    private final Button ownedBtn = new Button("Моя полка");
    private final Button wishlistBtn = new Button("Вишлист");

    public Parent createView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #121212;");

        // Верхняя панель
        Label title = new Label("FragranceShelf");
        title.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 22px; -fx-font-weight: bold;");

        HBox tabs = new HBox(10, ownedBtn, wishlistBtn);
        tabs.setAlignment(Pos.CENTER_LEFT);

        ownedBtn.setOnAction(e -> showFragrances(service.getOwned(), true));
        wishlistBtn.setOnAction(e -> showFragrances(service.getWishlist(), false));

        VBox header = new VBox(12, title, tabs);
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

        // По умолчанию открываем "Моя полка"
        showFragrances(service.getOwned(), true);
        return root;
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