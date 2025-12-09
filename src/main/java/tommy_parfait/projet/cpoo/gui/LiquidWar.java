package tommy_parfait.projet.cpoo.gui;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.MouseEvent;

public class LiquidWar extends Canvas {

    private static final int SIZE = 400;
    private final GraphicsContext gc;

    public LiquidWar() {
        super(SIZE, SIZE);
        this.gc = this.getGraphicsContext2D();

        initialiserJeu();
        initialiserControles();
        lancerBoucleDeJeu();
    }

    private void initialiserJeu() {
        // TODO: Créer Equipes Particules
    }

    private void initialiserControles() {
        this.setOnMousePressed((MouseEvent e) -> {
            if (e.isPrimaryButtonDown()) {
                // TODO: MAJ position de l'équipe
            }
        });

        this.setOnMouseDragged((MouseEvent e) -> {
            if (e.isPrimaryButtonDown()) {
                // MAJ position de l'équipe pendant le déplacement
            }
        });
    }

    private void lancerBoucleDeJeu() {
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();
                render();
            }
        };
        timer.start();
    }

    private void update() {
        // TODO: Recalculer les gradients (Chemins)
        // TODO: Gérer grille d'occupation
        // TODO: Déplacer les particules
    }

    private void render() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, getWidth(), getHeight());

        // TODO: Dessiner les curseurs des équipes
        // TODO: Dessiner toutes les particules
    }
}
