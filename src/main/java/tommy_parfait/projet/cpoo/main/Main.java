package tommy_parfait.projet.cpoo.main;

import tommy_parfait.projet.cpoo.gui.LiquidWar;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import tommy_parfait.projet.cpoo.gui.MenuView;
import javafx.scene.control.Alert;

public class Main extends Application {
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        afficherMenu();
    }

    /**
     * Affiche le menu et config les actions des boutons
     */
    public void afficherMenu() {
        MenuView menuView = new MenuView();

        menuView.getBtnJouer().setOnAction(e -> lancerLeJeu());

        menuView.getBtnAide().setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Aide");
            alert.setHeaderText("Instructions");
            alert.setContentText("Utilisez la souris pour déplacer le curseur de votre équipe.\n");
            alert.showAndWait();
        });

        menuView.getBtnQuitter().setOnAction(e -> primaryStage.close());

        Scene scene = new Scene(menuView, 400, 400);
        primaryStage.setTitle("Liquid War - Menu");
        primaryStage.setScene(scene);
        
        primaryStage.setResizable(false);
        
        primaryStage.show();
    }


    /**
     * Bascule vers la scène de jeu
     */
    private void lancerLeJeu() {
        LiquidWar game = new LiquidWar();

        StackPane root = new StackPane();
        root.getChildren().add(game);

        Scene scene = new Scene(root, game.getWidth(), game.getHeight());

        primaryStage.setTitle("Liquid War - En cours");
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}