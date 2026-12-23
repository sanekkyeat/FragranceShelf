package org.example.fragranceshelf;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.fragranceshelf.controller.ShelfController;

public class FragranceShelfApp extends Application {
    @Override
    public void start(Stage stage) {
        ShelfController controller = new ShelfController();
        Scene scene = new Scene(controller.createView(), 960, 640);

        stage.setTitle("FragranceShelf");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}