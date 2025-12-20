package tommy_parfait.projet.cpoo.main;

import tommy_parfait.projet.cpoo.gui.LiquidWar;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        LiquidWar game = new LiquidWar();

        StackPane root = new StackPane();
        root.getChildren().add(game);

        Scene scene = new Scene(root, game.getWidth(), game.getWidth());

        primaryStage.setTitle("Liquid War");
        primaryStage.setScene(scene);
        
        primaryStage.setResizable(false);
        
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}