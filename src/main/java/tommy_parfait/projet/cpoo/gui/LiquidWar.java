package tommy_parfait.projet.cpoo.gui;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.image.WritableImage;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ForkJoinTask;
import java.util.function.Consumer;

public final class LiquidWar extends Canvas {

    /**
     * Représente la taille de la grille
     */
    private static final int SIZE = 400;

    /**
     * Pour le visuel: Représente par quel facteur multiplier chaque pixel de la grille<br>
     * (ie: SCALE = 2 veut dire que chaque case de la grille sera représenté par un carré de 2x2)<br>
     * <b>SCALE doit être strictement positif!</b>
     */
    private static final int SCALE = 2;

    /**
     * Représente le nombre de particules que chaque équipe commence
     */
    private static final int NOMBRE_PARTICULES = 1000;

    /**
     * Définit le nombre de mise à jour par seconde
     */
    public static final int UPDATE_RATE = 60;

    private final GraphicsContext gc;
    private final GameMode gameMode;
    private boolean z, q, s, d;
    private boolean up, down, left, right;

    private List<Team> teams;
    private List<Particule> particules;
    private GrilleJeu<Element> grilleOccupation;
    private Team teamDeplace = null;
    private final Gradient.GradientBuilder builder = GradientClassique::of;
    private WritableImage backgroundImage;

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

        for (int x = 150; x < 250; x++) {
            grilleOccupation.setCase(x, 150, Element.MUR);
            grilleOccupation.setCase(x, 250, Element.MUR);
        }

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

        Canvas tempCanvas = new Canvas(SIZE * SCALE, SIZE * SCALE);
        GraphicsContext tempGc = tempCanvas.getGraphicsContext2D();

        tempGc.setFill(Color.BLACK);
        tempGc.fillRect(0, 0, tempCanvas.getWidth(), tempCanvas.getHeight());
        tempGc.setFill(Color.WHITE);
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                if (grilleOccupation.estMur(x, y)) {
                    tempGc.fillRect(x * SCALE, y * SCALE, SCALE, SCALE);
                }
            }
        }
        this.backgroundImage = tempCanvas.snapshot(null, null);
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

        if(gameMode == GameMode.VERSUS_IA){
            this.setOnMousePressed((MouseEvent e) -> {
                teamDeplace = null;
                Team t = teams.get(0);
                Coordonnees actualCoords = getActualCoords(e.getX(), e.getY());
                if (t.getCurseur().estDedans(actualCoords.getX(), actualCoords.getY())) {
                    teamDeplace = t;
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
        double tempsParFrame = 1.0 / UPDATE_RATE;

        AnimationTimer timer = new AnimationTimer() {
            private long tempsLastFrame = -1;

            @Override
            public void handle(long now) {
                long tempsDepuisLast = (now - tempsLastFrame) / 100_000_000;
                if (tempsDepuisLast >= tempsParFrame) {
                    tempsLastFrame = now;
                    update();
                }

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

        if (gameMode == GameMode.VERSUS_IA) {
            updateIA();
        }

        forEachAsyncSync(teams, team -> team.recalculerGradient(grilleOccupation));
        forEachAsyncSync(particules, p -> p.agir(p.getEquipe().getGradient(), grilleOccupation));
    }

    /**
     * Execute une fonction sur les éléments d'une liste sur des threads en parallèle, et attends leur synchronisation
     * @param elements Liste d'élément
     * @param f La fonction à appliquer
     * @param <T> Le type des éléments
     */
    private <T> void forEachAsyncSync(List<T> elements, Consumer<T> f) {
        List<ForkJoinTask<?>> tasks = new ArrayList<>();

        elements.forEach(elt -> tasks.add(ForkJoinTask.adapt(() -> f.accept(elt)).fork()));
        tasks.forEach(ForkJoinTask::join);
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

    if (backgroundImage != null) {
        gc.drawImage(backgroundImage, 0, 0);
    } else {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, getWidth(), getHeight());
    }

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

    private void updateIA() {
        
        Team iaTeam = teams.get(1);
        Team adversaire = teams.get(0);

        Coordonnees cible = adversaire.getCurseur().centre();
        Coordonnees currentPos = iaTeam.getCurseur().centre();

        int dx = Integer.compare(cible.getX(), currentPos.getX());
        int dy = Integer.compare(cible.getY(), currentPos.getY());

        int speed = 5;
        int nextX = currentPos.getX() + (dx * speed);
        int nextY = currentPos.getY() + (dy * speed);

        if (grilleOccupation.estDedans(nextX, nextY)) {
            iaTeam.mettreAJourCurseur(Coordonnees.of(nextX, nextY));
        }

    }
}
