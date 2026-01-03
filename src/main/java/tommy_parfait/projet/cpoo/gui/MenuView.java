package tommy_parfait.projet.cpoo.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public final class MenuView extends VBox {

    private final Button btnJouer;
    private final Button btnLocal;
    private final Button btnIA;
    private final Button btnAide;
    private final Button btnQuitter;

    /**
     * Constructeur de la vue du menu principal
     */
    public MenuView() {
        super(20);
        this.setAlignment(Pos.CENTER);
        this.setStyle("-fx-background-color: #4a4a4aff;");


        Label titre = new Label("LIQUID WAR");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 40));
        titre.setTextFill(Color.WHITE);

        btnJouer = creerBouton("JOUER");
        btnLocal = creerBouton("LOCAL");
        btnIA = creerBouton("VERSUS IA");
        btnAide = creerBouton("AIDE");
        btnQuitter = creerBouton("QUITTER");

        this.getChildren().addAll(titre, btnJouer, btnLocal, btnIA, btnAide, btnQuitter);
    }

    private Button creerBouton(String texte) {
        Button b = new Button(texte);
        b.setMinWidth(150);
        b.setStyle("-fx-font-size: 16px; -fx-base: #004488ff; -fx-text-fill: white;");
        return b;
    }

    public Button getBtnJouer() {
        return btnJouer; 
    }
    public Button getBtnAide() {
        return btnAide; 
    }
    public Button getBtnQuitter() {
        return btnQuitter; 
    }
    public Button getBtnLocal() {
        return btnLocal;
    }
    public Button getBtnIA() {
        return btnIA;
    }
}