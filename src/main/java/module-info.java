module org.example.fragranceshelf {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.fragranceshelf to javafx.fxml;
    exports org.example.fragranceshelf;
    exports org.example.fragranceshelf.controller;
    opens org.example.fragranceshelf.controller to javafx.fxml;
}