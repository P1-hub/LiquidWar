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
import tommy_parfait.projet.cpoo.utils.GameMode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LiquidWar extends Canvas {

    /**
     * Représente la taille de la grille
     */
    private static final int SIZE = 400;

    /**
     * Pour le visuel: Représente par quel facteur multiplier chaque pixel de la grille<br>
     * (ie: SCALE = 2 veut dire que chaque case de la grille sera représenté par un carré de 2x2)<br>
     * <b>SCALE doit être strictement positif!</b>
     */
    private static final int SCALE = 3;

    /**
     * Représente le nombre de particules que chaque équipe commence
     */
    private static final int NOMBRE_PARTICULES = 1000;

    private final GraphicsContext gc;
    private final GameMode gameMode;
    private boolean z, q, s, d;
    private boolean up, down, left, right;

    private List<Team> teams;
    private List<Particule> particules;
    private GrilleJeu<Element> grilleOccupation;
    private Team teamDeplace = null;
    private final Gradient.GradientBuilder builder = GradientClassique::of;

    public LiquidWar(GameMode gameMode) {
        super(SIZE * SCALE, SIZE * SCALE);
        this.gameMode = gameMode;
        this.gc = this.getGraphicsContext2D();

        this.setFocusTraversable(true);

        initialiserJeu();
        initialiserControles();
        lancerBoucleDeJeu();
    }

    public LiquidWar() {
        this(GameMode.NORMAL);
    }

    private void initialiserJeu() {
        teams = new ArrayList<>();
        int positionCoin = SIZE / 4;

        teams.add(new Team("Bleu", Color.CYAN, Coordonnees.of(positionCoin, positionCoin), builder));
        teams.add(new Team("Rouge", Color.RED, Coordonnees.of(3 * positionCoin, 3 * positionCoin), builder));

        particules = new ArrayList<>();
        grilleOccupation = new GrilleImpl(SIZE);

        Random rand = new Random();
        for (Team t : teams) {
            for (int i = 0; i < NOMBRE_PARTICULES; i++) {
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

    private Coordonnees getActualCoords(double x, double y) {
        return Coordonnees.of((int) x / SCALE, (int) y / SCALE);
    }

    private void initialiserControles() {
        if (gameMode == GameMode.NORMAL) {
            this.setOnMousePressed((MouseEvent e) -> {
                teamDeplace = null;
                for (Team t : teams) {
                    Coordonnees actualCoords = getActualCoords(e.getX(), e.getY());
                    if (t.getCurseur().estDedans(actualCoords.getX(), actualCoords.getY())) {
                        teamDeplace = t;
                        break;
                    }
                }
            });
        

            this.setOnMouseDragged((MouseEvent e) -> {
                if (teamDeplace != null) {
                    Coordonnees actualCoords = getActualCoords(e.getX(), e.getY());
                    int x = actualCoords.getX();
                    int y = actualCoords.getY();

                    if (!grilleOccupation.estDedans(x, y)) return;
                    teamDeplace.mettreAJourCurseur(actualCoords);
                }
            });

            this.setOnMouseReleased((MouseEvent e) -> teamDeplace = null);
        }


        if (gameMode == GameMode.LOCAL) {
            this.setOnKeyPressed((KeyEvent e) -> updateKey(e.getCode(), true));
            this.setOnKeyReleased((KeyEvent e) -> updateKey(e.getCode(), false));
        }
    }

    private void updateKey(KeyCode code, boolean pressed) {
        switch (code) {
            case Z -> z = pressed;
            case S -> s = pressed;
            case Q -> q = pressed;
            case D -> d = pressed;
            case UP -> up = pressed;
            case DOWN -> down = pressed;
            case LEFT -> left = pressed;
            case RIGHT -> right = pressed;
        }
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


        if (gameMode == GameMode.LOCAL) {
            deplacerEquipeClavier(teams.get(0), z, s, q, d);
            deplacerEquipeClavier(teams.get(1), up, down, left, right);
        }

        HashMap<Team, Gradient> gradients = new HashMap<>();
        forEachAsyncSync(teams, team -> gradients.put(team, team.recalculerGradient(grilleOccupation)));
        forEachAsyncSync(particules, p -> p.agir(gradients.get(p.getEquipe()), grilleOccupation));

    /**
     * Execute une fonction sur les éléments d'une liste sur des threads en parallèle, et attends leur synchronisation
     * @param elements Liste d'élément
     * @param f La fonction à appliquer
     * @param <T> Le type des éléments
     */
    private <T> void forEachAsyncSync(List<T> elements, Consumer<T> f) {
        try (var executor = Executors.newFixedThreadPool(elements.size())) {
            // Lance le calcul de gradients sur des threads séparés
            var futures = elements.stream().map(elt -> executor.submit(() -> f.accept(elt))).toList();

            // Attends que tout les calculs de gradients se terminent avant de lancer les actions sur les particules
            futures.forEach(future -> {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    private void deplacerEquipeClavier(Team equipe, boolean haut, boolean bas, boolean gauche, boolean droite) {
        int dx = 0, dy = 0, speed = 4;

        if (haut) dy -= speed;
        if (bas) dy += speed;
        if (gauche) dx -= speed;
        if (droite) dx += speed;

        if (dx != 0 || dy != 0) {
            Coordonnees oldPos = equipe.getCurseur().centre();
            int newX = oldPos.getX() + dx;
            int newY = oldPos.getY() + dy;

            if (grilleOccupation.estDedans(newX, newY)) {
                equipe.mettreAJourCurseur(Coordonnees.of(newX, newY));
            }
        }
    }

    private void render() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, getWidth(), getHeight());

        for (Particule p : particules) {
            gc.setFill(p.getCouleurRendu());
            gc.fillRect(p.getPosition().getX() * SCALE, p.getPosition().getY() * SCALE, SCALE, SCALE);
        }

        for (Team t : teams) {
            Curseur c = t.getCurseur();
            gc.setStroke(t.getCouleur());
            gc.setLineWidth(2 * SCALE);
            gc.strokeOval(
                    (c.centre().getX() - c.radius()) * SCALE,
                    (c.centre().getY() - c.radius()) * SCALE,
                    (c.radius() * 2) * SCALE,
                    (c.radius() * 2) * SCALE
            );
        }
    }
}
