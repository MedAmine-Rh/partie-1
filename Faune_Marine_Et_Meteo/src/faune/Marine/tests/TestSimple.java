package faune.Marine.tests;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class TestSimple extends Application {
    
    public static void main(String[] args) {
        System.out.println("Démarrage du test simple...");
        launch(args);
    }
    
    @Override
    public void start(Stage primaryStage) {
        System.out.println("Fenêtre en cours de création...");
        
        Label label = new Label("✅ TEST RÉUSSI !");
        label.setStyle("-fx-font-size: 24px; -fx-text-fill: green;");
        
        StackPane root = new StackPane(label);
        Scene scene = new Scene(root, 400, 300);
        
        primaryStage.setTitle("Test JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        System.out.println("Fenêtre affichée !");
    }
}