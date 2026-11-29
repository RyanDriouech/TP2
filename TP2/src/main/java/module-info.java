module com.example.tp2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.compiler;
    requires java.management;
    requires jdk.jshell;
    requires javafx.graphics;
    requires javafx.media;
    requires com.google.gson;


    opens com.example.tp2 to javafx.fxml;
    exports com.example.tp2;
    exports com.example.tp2.GameObjects;
    opens com.example.tp2.GameObjects to javafx.fxml;
    exports com.example.tp2.GameObjects.Projectiles;
    opens com.example.tp2.GameObjects.Projectiles to javafx.fxml;
    exports com.example.tp2.types;
    opens com.example.tp2.types to javafx.fxml;
    exports com.example.tp2.GameObjects.Enemies;
    opens com.example.tp2.GameObjects.Enemies to javafx.fxml;
}