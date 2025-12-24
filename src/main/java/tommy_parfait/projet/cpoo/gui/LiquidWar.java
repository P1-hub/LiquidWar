package tommy_parfait.projet.cpoo.gui;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.MouseEvent;

import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.gradient.GradientClassique;
import tommy_parfait.projet.cpoo.grille.GrilleImpl;
import tommy_parfait.projet.cpoo.grille.GrilleJeu;
import tommy_parfait.projet.cpoo.model.Particule;
import tommy_parfait.projet.cpoo.model.Team;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.model.Curseur;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LiquidWar extends Canvas {

    private static final int SIZE = 400;
    private final GraphicsContext gc;

    private List<Team> teams;
    private List<Particule> particules;
    private GrilleJeu<Element> grilleOccupation;
    private Team teamDeplace = null;
    private final Gradient.GradientBuilder builder = GradientClassique::of;

    public LiquidWar() {
        super(SIZE, SIZE);
        this.gc = this.getGraphicsContext2D();

        initialiserJeu();
        initialiserControles();
        lancerBoucleDeJeu();
    }

    private void initialiserJeu() {
        teams = new ArrayList<>();
        teams.add(new Team("Bleu", Color.CYAN, Coordonnees.of(100, 100), builder));
        teams.add(new Team("Rouge", Color.RED, Coordonnees.of(300, 300), builder));

        particules = new ArrayList<>();
        grilleOccupation = new GrilleImpl(SIZE);

        Random rand = new Random();
        for (Team t : teams) {
            for (int i = 0; i < 1000; i++) {
                int x, y;
                do {
                    x = rand.nextInt(SIZE);
                    y = rand.nextInt(SIZE);
                } while (grilleOccupation.getCase(x, y) != null);

                Particule p = new Particule(Coordonnees.of(x, y), t);
                particules.add(p);
                grilleOccupation.setCase(x, y, p);
            }
        }
    }

    private void initialiserControles() {
        this.setOnMousePressed((MouseEvent e) -> {
            teamDeplace = null;
            
            int mouseX = (int) e.getX();
            int mouseY = (int) e.getY();

            for (Team t : teams) {
                if (t.getCurseur().estDedans(mouseX, mouseY)) {
                    teamDeplace = t;
                    break;
                }
            }
        });

        this.setOnMouseDragged((MouseEvent e) -> {
            if (teamDeplace != null) {
                if (!grilleOccupation.estDedans((int) e.getX(), (int) e.getY())) return;
                teamDeplace.mettreAJourCurseur(Coordonnees.of((int) e.getX(), (int) e.getY()));
            }
        });

        this.setOnMouseReleased((MouseEvent e) -> teamDeplace = null);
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
        for (Team t : teams) {
            t.recalculerGradient(grilleOccupation);
        }

        for (Particule p : particules) {
            p.agir(p.getEquipe().getGradient(), grilleOccupation);
        }
    }

    private void render() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, getWidth(), getHeight());

        for (Particule p : particules) {
            gc.setFill(p.getCouleurRendu());
            gc.fillRect(p.getPosition().getX(), p.getPosition().getY(), 1, 1);
        }

        for (Team t : teams) {
            Curseur c = t.getCurseur();
            gc.setStroke(t.getCouleur());
            gc.setLineWidth(2);
            gc.strokeOval(
                c.centre().getX() - c.radius(), 
                c.centre().getY() - c.radius(), 
                c.radius() * 2, 
                c.radius() * 2
            );
        }
    }
}
