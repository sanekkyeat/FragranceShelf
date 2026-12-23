module org.example.fragranceshelf {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.fragranceshelf to javafx.fxml;
    exports org.example.fragranceshelf;
}