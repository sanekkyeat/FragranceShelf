package org.example.fragranceshelf.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.fragranceshelf.model.Fragrance;
import org.example.fragranceshelf.service.FragranceService;

import java.util.Arrays;
import java.util.List;

public class ShelfController {
    private enum Tab { OWNED, WISHLIST, CATALOG }

    private final FragranceService service = new FragranceService();
    private final FlowPane cardsPane = new FlowPane(16, 16);
    private final Button ownedBtn = new Button("Моя полка");
    private final Button wishlistBtn = new Button("Вишлист");
    private final Button catalogBtn = new Button("Каталог (Поиск)");
    private final HBox searchBar = new HBox(10);
    private final TextField searchField = new TextField();
    private final Label resultInfo = new Label();
    private final Button resetSimilarBtn = new Button("✕ Сбросить");
    private Tab currentTab = Tab.OWNED;

    public Parent createView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #121212;");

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

        HBox tabs = new HBox(10, ownedBtn, wishlistBtn, catalogBtn);
        tabs.setAlignment(Pos.CENTER_LEFT);

        ownedBtn.setOnAction(e -> switchTab(Tab.OWNED));
        wishlistBtn.setOnAction(e -> switchTab(Tab.WISHLIST));
        catalogBtn.setOnAction(e -> switchTab(Tab.CATALOG));

        searchField.setPromptText("Поиск по бренду, названию, ноте или аккорду (например: Dior, vanilla, vetiver)...");
        searchField.setPrefWidth(460);
        searchField.setStyle(
                "-fx-background-color: #252525;" +
                        "-fx-text-fill: #FFFFFF;" +
                        "-fx-prompt-text-fill: #777777;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #3A3A3A;" +
                        "-fx-border-radius: 8;" +
                        "-fx-padding: 8 12;"
        );
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (currentTab == Tab.CATALOG) {
                refreshCatalog();
            }
        });

        resultInfo.setStyle("-fx-text-fill: #888888; -fx-font-size: 12px;");

        resetSimilarBtn.setStyle(
                "-fx-background-color: #3A1F1F;" +
                        "-fx-text-fill: #FF7B7B;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 5 10;" +
                        "-fx-cursor: hand;"
        );
        resetSimilarBtn.setVisible(false);
        resetSimilarBtn.setManaged(false);
        resetSimilarBtn.setOnAction(e -> {
            resetSimilarBtn.setVisible(false);
            resetSimilarBtn.setManaged(false);
            refreshCatalog();
        });

        searchBar.getChildren().addAll(searchField, resultInfo, resetSimilarBtn);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setVisible(false);
        searchBar.setManaged(false);

        VBox header = new VBox(12, topRow, tabs, searchBar);
        header.setPadding(new Insets(20, 24, 16, 24));
        header.setStyle("-fx-background-color: #1A1A1A; -fx-border-color: #2A2A2A; -fx-border-width: 0 0 1 0;");

        cardsPane.setPadding(new Insets(24));
        cardsPane.setStyle("-fx-background-color: #121212;");

        ScrollPane scrollPane = new ScrollPane(cardsPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #121212; -fx-background-color: transparent;");

        root.setTop(header);
        root.setCenter(scrollPane);

        switchTab(Tab.OWNED);
        return root;
    }

    private void showSimilarResults(Fragrance target) {
        List<Fragrance> similar = service.findSimilar(target, 20);
        currentTab = Tab.CATALOG;

        String activeStyle = "-fx-background-color: #E0A96D; -fx-text-fill: #121212; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16; -fx-cursor: hand;";
        String inactiveStyle = "-fx-background-color: #2A2A2A; -fx-text-fill: #CCCCCC; -fx-background-radius: 8; -fx-padding: 8 16; -fx-cursor: hand;";

        ownedBtn.setStyle(inactiveStyle);
        wishlistBtn.setStyle(inactiveStyle);
        catalogBtn.setStyle(activeStyle);

        searchBar.setVisible(true);
        searchBar.setManaged(true);
        searchField.clear();
        resultInfo.setText("Похожие на «" + target.getBrand() + " — " + target.getName() + "»: найдено " + similar.size());
        resetSimilarBtn.setVisible(true);
        resetSimilarBtn.setManaged(true);

        renderCards(similar, true);
    }

    private void switchTab(Tab tab) {
        currentTab = tab;

        String activeStyle = "-fx-background-color: #E0A96D; -fx-text-fill: #121212; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16; -fx-cursor: hand;";
        String inactiveStyle = "-fx-background-color: #2A2A2A; -fx-text-fill: #CCCCCC; -fx-background-radius: 8; -fx-padding: 8 16; -fx-cursor: hand;";

        ownedBtn.setStyle(tab == Tab.OWNED ? activeStyle : inactiveStyle);
        wishlistBtn.setStyle(tab == Tab.WISHLIST ? activeStyle : inactiveStyle);
        catalogBtn.setStyle(tab == Tab.CATALOG ? activeStyle : inactiveStyle);

        boolean isCatalog = (tab == Tab.CATALOG);
        searchBar.setVisible(isCatalog);
        searchBar.setManaged(isCatalog);

        if (tab == Tab.OWNED) {
            renderCards(service.getOwned(), false);
        } else if (tab == Tab.WISHLIST) {
            renderCards(service.getWishlist(), false);
        } else {
            refreshCatalog();
        }
    }

    private void refreshCatalog() {
        resetSimilarBtn.setVisible(false);
        resetSimilarBtn.setManaged(false);
        List<Fragrance> found = service.searchCatalog(searchField.getText(), 40);
        resultInfo.setText("Показано: " + found.size() + " из " + service.getCatalog().size());
        renderCards(found, true);
    }

    private void renderCards(List<Fragrance> list, boolean isCatalogView) {
        cardsPane.getChildren().clear();
        for (Fragrance f : list) {
            cardsPane.getChildren().add(createCard(f, isCatalogView));
        }
    }

    private VBox createCard(Fragrance f, boolean isCatalogView) {
        VBox card = new VBox(8);
        card.setPrefWidth(220);
        card.setPadding(new Insets(16));

        String baseStyle =
                "-fx-background-color: #1E1E1E;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #2E2E2E;" +
                        "-fx-border-radius: 12;" +
                        "-fx-cursor: hand;";
        String hoverStyle =
                "-fx-background-color: #252525;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E0A96D;" +
                        "-fx-border-radius: 12;" +
                        "-fx-cursor: hand;";

        card.setStyle(baseStyle);
        card.setOnMouseEntered(e -> card.setStyle(hoverStyle));
        card.setOnMouseExited(e -> card.setStyle(baseStyle));
        card.setOnMouseClicked(e -> showDetailsDialog(f, isCatalogView));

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

        if (f.getRating() > 0) {
            Label rating = new Label("★ " + f.getRating() + (isCatalogView ? " / 5" : " / 10"));
            rating.setStyle("-fx-text-fill: #FFD166; -fx-font-size: 12px; -fx-font-weight: bold;");
            card.getChildren().add(rating);
        }

        if (isCatalogView) {
            Button toShelfBtn = new Button("+ На полку");
            toShelfBtn.setStyle("-fx-background-color: #E0A96D; -fx-text-fill: #121212; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 5 10; -fx-cursor: hand;");
            toShelfBtn.setOnAction(e -> {
                e.consume();
                service.addFragrance(copyWithStatus(f, true));
                toShelfBtn.setText("Добавлено ✓");
                toShelfBtn.setDisable(true);
            });

            Button toWishBtn = new Button("В вишлист");
            toWishBtn.setStyle("-fx-background-color: #2A2A2A; -fx-text-fill: #CCCCCC; -fx-font-size: 11px; -fx-background-radius: 6; -fx-padding: 5 10; -fx-cursor: hand;");
            toWishBtn.setOnAction(e -> {
                e.consume();
                service.addFragrance(copyWithStatus(f, false));
                toWishBtn.setText("В вишлисте ✓");
                toWishBtn.setDisable(true);
            });

            HBox actions = new HBox(8, toShelfBtn, toWishBtn);
            actions.setPadding(new Insets(6, 0, 0, 0));
            card.getChildren().add(actions);
        }

        return card;
    }

    private void showDetailsDialog(Fragrance f, boolean isCatalogView) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(f.getBrand() + " — " + f.getName());

        VBox content = new VBox(14);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #1A1A1A;");

        Label brand = new Label(f.getBrand().toUpperCase());
        brand.setStyle("-fx-text-fill: #E0A96D; -fx-font-size: 12px; -fx-font-weight: bold;");

        Label name = new Label(f.getName());
        name.setWrapText(true);
        name.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 22px; -fx-font-weight: bold;");

        Label meta = new Label(f.getConcentration() + " • " + f.getSeason() +
                (f.getRating() > 0 ? " • ★ " + f.getRating() : ""));
        meta.setStyle("-fx-text-fill: #BBBBBB; -fx-font-size: 13px;");

        VBox pyramid = new VBox(8,
                createNoteRow("Верхние ноты:", f.getTopNotes()),
                createNoteRow("Ноты сердца:", f.getMiddleNotes()),
                createNoteRow("Базовые ноты:", f.getBaseNotes()),
                createNoteRow("Аккорды:", f.getAccords())
        );
        pyramid.setPadding(new Insets(14));
        pyramid.setStyle("-fx-background-color: #242424; -fx-background-radius: 10;");

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Button similarBtn = new Button("Найти похожие");
        similarBtn.setStyle(
                "-fx-background-color: #263238;" +
                        "-fx-text-fill: #80CBC4;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8 14;" +
                        "-fx-cursor: hand;"
        );
        similarBtn.setOnAction(e -> {
            stage.close();
            showSimilarResults(f);
        });
        buttons.getChildren().add(similarBtn);

        if (isCatalogView) {
            Button toShelfBtn = new Button("+ На полку");
            toShelfBtn.setStyle("-fx-background-color: #E0A96D; -fx-text-fill: #121212; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 14; -fx-cursor: hand;");
            toShelfBtn.setOnAction(e -> {
                service.addFragrance(copyWithStatus(f, true));
                stage.close();
                switchTab(Tab.OWNED);
            });

            Button toWishBtn = new Button("В вишлист");
            toWishBtn.setStyle("-fx-background-color: #2E2E2E; -fx-text-fill: #FFFFFF; -fx-background-radius: 8; -fx-padding: 8 14; -fx-cursor: hand;");
            toWishBtn.setOnAction(e -> {
                service.addFragrance(copyWithStatus(f, false));
                stage.close();
                switchTab(Tab.WISHLIST);
            });

            buttons.getChildren().addAll(toWishBtn, toShelfBtn);
        } else {
            if (!f.isOwned()) {
                Button moveBtn = new Button("Перенести на полку");
                moveBtn.setStyle("-fx-background-color: #E0A96D; -fx-text-fill: #121212; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 14; -fx-cursor: hand;");
                moveBtn.setOnAction(e -> {
                    service.moveToShelf(f);
                    stage.close();
                    switchTab(Tab.OWNED);
                });
                buttons.getChildren().add(moveBtn);
            }

            Button deleteBtn = new Button("Удалить");
            deleteBtn.setStyle("-fx-background-color: #3A1F1F; -fx-text-fill: #FF7B7B; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 14; -fx-cursor: hand;");
            deleteBtn.setOnAction(e -> {
                service.removeFragrance(f);
                stage.close();
                switchTab(currentTab);
            });
            buttons.getChildren().add(deleteBtn);
        }

        Button closeBtn = new Button("Закрыть");
        closeBtn.setStyle("-fx-background-color: #2E2E2E; -fx-text-fill: #CCCCCC; -fx-background-radius: 8; -fx-padding: 8 14; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> stage.close());
        buttons.getChildren().add(closeBtn);

        content.getChildren().addAll(brand, name, meta, pyramid, buttons);

        Scene scene = new Scene(content, 480, 380);
        stage.setScene(scene);
        stage.showAndWait();
    }

    private VBox createNoteRow(String title, List<String> notes) {
        Label header = new Label(title);
        header.setStyle("-fx-text-fill: #E0A96D; -fx-font-size: 12px; -fx-font-weight: bold;");

        String text = (notes == null || notes.isEmpty()) ? "—" : String.join(", ", notes);
        Label body = new Label(text);
        body.setWrapText(true);
        body.setStyle("-fx-text-fill: #EEEEEE; -fx-font-size: 13px;");

        return new VBox(2, header, body);
    }

    private Fragrance copyWithStatus(Fragrance source, boolean owned) {
        return new Fragrance(
                source.getName(),
                source.getBrand(),
                source.getConcentration(),
                source.getTopNotes(),
                source.getMiddleNotes(),
                source.getBaseNotes(),
                source.getAccords(),
                source.getSeason(),
                owned,
                source.getRating()
        );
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
        ownedCheck.setSelected(currentTab != Tab.WISHLIST);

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
            switchTab(newFragrance.isOwned() ? Tab.OWNED : Tab.WISHLIST);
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
}