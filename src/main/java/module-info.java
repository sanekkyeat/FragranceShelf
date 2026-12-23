module org.example.fragranceshelf {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.example.fragranceshelf to javafx.fxml;
    opens org.example.fragranceshelf.controller to javafx.fxml;

    exports org.example.fragranceshelf;
    exports org.example.fragranceshelf.controller;
    exports org.example.fragranceshelf.model;
    exports org.example.fragranceshelf.service;
}