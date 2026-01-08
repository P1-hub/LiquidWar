package tommy_parfait.projet.cpoo.main;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.elements.*;
import tommy_parfait.projet.cpoo.gradient.GradientClassique;
import tommy_parfait.projet.cpoo.grille.GrilleImpl;
import tommy_parfait.projet.cpoo.gui.LiquidWar;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import tommy_parfait.projet.cpoo.gui.MenuView;
import javafx.scene.control.Alert;
import tommy_parfait.projet.cpoo.model.CurseurImpl;
import tommy_parfait.projet.cpoo.model.Particule;
import tommy_parfait.projet.cpoo.model.Team;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.GameMode;
import javafx.application.Platform;

public class Main extends Application {
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        Thread.currentThread().setUncaughtExceptionHandler((thread, throwable) -> afficherErreur(throwable));
        this.primaryStage = primaryStage;
        afficherMenu();
    }

    /**
     * Affiche le menu et config les actions des boutons
     */
    public void afficherMenu() {
        MenuView menuView = new MenuView();

        menuView.getBtnJouer().setOnAction(e -> lancerLeJeu(GameMode.NORMAL));
        menuView.getBtnLocal().setOnAction(e -> lancerLeJeu(GameMode.LOCAL));
        menuView.getBtnIA().setOnAction(e -> lancerLeJeu(GameMode.VERSUS_IA));

        menuView.getBtnAide().setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Aide");
            alert.setHeaderText("Instructions");
            alert.setContentText(
                "SOLO : La souris contrôle n'importe quel curseur.\n\n" +
                "LOCAL :\n" +
                "- Bleu : z q s d\n" +
                "- Rouge : Flèches du clavier"
        );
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
    private void lancerLeJeu(GameMode mode) {
        LiquidWar game = new LiquidWar(mode, new Data());

        StackPane root = new StackPane();
        root.getChildren().add(game);

        Scene scene = new Scene(root, game.getWidth(), game.getHeight());

        primaryStage.setTitle("Liquid War - En cours");
        primaryStage.setScene(scene);

        game.requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void afficherErreur(Throwable e) {
        e.printStackTrace();
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Une erreur est survenue");
            alert.setContentText(e.toString());
            alert.showAndWait();
        });
    }


    public static class Data implements LiquidWarData {

        @Override
        public Gradient gradientBuilder(GrilleJeu<Element> g, Curseur c) {
            return GradientClassique.of(g, c);
        }

        @Override
        public GrilleJeu<Element> gridBuilder(int size) {
            return new GrilleImpl(size);
        }

        @Override
        public Curseur curseurBuilder(double radius, Coordonnees c) {
            return new CurseurImpl(radius, c);
        }

        @Override
        public Equipe equipeBuilder(String nom, Color couleur, Coordonnees start, Curseur.CurseurBuilder curseurBuilder, Gradient.GradientBuilder gradientBuilder) {
            return new Team(nom, couleur, start, curseurBuilder, gradientBuilder);
        }

        @Override
        public Vulnerable vulnerableBuilder(Coordonnees c, Equipe e) {
            return new Particule(c, e);
        }
    }
}