module com.example.tp2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.compiler;
    requires java.management;
    requires jdk.jshell;
    requires javafx.graphics;
    requires javafx.media;
    requires com.google.gson;


    opens com.example.tp2 to javafx.fxml, com.google.gson;
    exports com.example.tp2;
    exports com.example.tp2.game.GameObjects;
    opens com.example.tp2.game.GameObjects to javafx.fxml, com.google.gson;
    exports com.example.tp2.game.GameObjects.Projectiles;
    opens com.example.tp2.game.GameObjects.Projectiles to javafx.fxml, com.google.gson;
    exports com.example.tp2.game.types;
    opens com.example.tp2.game.types to javafx.fxml, com.google.gson;
    exports com.example.tp2.game.GameObjects.Enemies;
    opens com.example.tp2.game.GameObjects.Enemies to javafx.fxml, com.google.gson;
    exports com.example.tp2.game;
    opens com.example.tp2.game to javafx.fxml, com.google.gson;
}