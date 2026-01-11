package tommy_parfait.projet.cpoo.gui;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.image.WritableImage;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;
import javafx.scene.text.FontPosture;   
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;

import tommy_parfait.projet.cpoo.elements.*;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.GameMode;

import java.util.ArrayList;
import java.util.HashMap;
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

    private List<Equipe> teams;
    private List<Vulnerable> particules;
    private GrilleJeu<Element> grilleOccupation;
    private Equipe teamDeplace = null;
    private WritableImage backgroundImage;

    private final LiquidWarData data;

    public LiquidWar(GameMode gameMode, LiquidWarData data) {
        super(SIZE * SCALE, SIZE * SCALE);
        this.gameMode = gameMode;
        this.gc = this.getGraphicsContext2D();

        this.data = data;

        this.setFocusTraversable(true);

        initialiserJeu();
        initialiserControles();
        lancerBoucleDeJeu();
    }

    private void initialiserJeu() {
        teams = new ArrayList<>();
        int positionCoin = SIZE / 4;

        teams.add(data.equipeBuilder("Bleu", Color.BLUE, Coordonnees.of(positionCoin, positionCoin)));
        teams.add(data.equipeBuilder("Rouge", Color.RED, Coordonnees.of(3 * positionCoin, 3 * positionCoin)));

        particules = new ArrayList<>();
        grilleOccupation = data.gridBuilder(SIZE);

        Random rand = new Random();
        int nombreDeMurs = 3;
        int safeRadius = 50;
        int epaisseur = 2;

        int mursPlaces = 0;
        int tentatives = 0;

        while (mursPlaces < nombreDeMurs && tentatives < 1000) {
            tentatives++;
            boolean estVertical = rand.nextBoolean();
            int longueur = rand.nextInt(20, 150);
            
            int largeur = estVertical ? epaisseur : longueur;
            int hauteur = estVertical ? longueur : epaisseur;

            int x = rand.nextInt(SIZE - largeur);
            int y = rand.nextInt(SIZE - hauteur);
            
            boolean positionValide = true;
            for (Equipe t : teams) {
                Coordonnees posJoueur = t.getCurseur().centre();
                if (posJoueur.getX() > x - safeRadius && posJoueur.getX() < x + largeur + safeRadius &&
                    posJoueur.getY() > y - safeRadius && posJoueur.getY() < y + hauteur + safeRadius) {
                    positionValide = false;
                    break;
                }
            }

            if (!positionValide) continue;

            for (int dx = 0; dx < largeur; dx++) {
                for (int dy = 0; dy < hauteur; dy++) {
                    grilleOccupation.setCase(x + dx, y + dy, Element.MUR);
                }
            }
            mursPlaces++;
        }

        for (Equipe t : teams) {
            for (int i = 0; i < NOMBRE_PARTICULES; i++) {
                int x, y;
                do {
                    x = rand.nextInt(SIZE);
                    y = rand.nextInt(SIZE);
                } while (grilleOccupation.getCase(x, y) != null);

                Vulnerable p = data.vulnerableBuilder(x, y, t);
                particules.add(p);
                grilleOccupation.setCase(x, y, p);
            }
        }

        Canvas tempCanvas = new Canvas(SIZE * SCALE, SIZE * SCALE);
        GraphicsContext tempGc = tempCanvas.getGraphicsContext2D();

        tempGc.setFill(Color.rgb(10, 10, 20));
        tempGc.fillRect(0, 0, tempCanvas.getWidth(), tempCanvas.getHeight());

        DropShadow glow = new DropShadow();
        glow.setColor(Color.CYAN);
        glow.setRadius(10);
        glow.setSpread(0.4);
        glow.setBlurType(BlurType.GAUSSIAN);
        tempGc.setEffect(glow);
        tempGc.setFill(Color.WHITE);

        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                if (grilleOccupation.estMur(x, y)) {
                    tempGc.fillRect(x * SCALE, y * SCALE, SCALE, SCALE);
                }
            }
        }

        tempGc.setEffect(null);

        this.backgroundImage = tempCanvas.snapshot(null, null);

    }
    

    private Coordonnees getActualCoords(double x, double y) {
        return Coordonnees.of((int) x / SCALE, (int) y / SCALE);
    }

    private void initialiserControles() {
        if (gameMode == GameMode.NORMAL) {
            this.setOnMousePressed((MouseEvent e) -> {
                teamDeplace = null;
                for (Equipe t : teams) {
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
                Equipe t = teams.get(0);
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
                try {
                    double tempsEcouleEnSecondes = (now - tempsLastFrame) / 1_000_000_000.0;
                    if (tempsEcouleEnSecondes >= tempsParFrame) {
                        tempsLastFrame = now;
                        update();
                    }
                    render();
                } catch (Exception e) {
                    this.stop();
                    e.printStackTrace();
                    afficherErreurSurJeu(e);
                }
            }
        };
        timer.start();
    }

    private void afficherErreurSurJeu(Exception e) {
        double w = getWidth();
        double h = getHeight();

        gc.setFill(Color.rgb(30, 30, 30, 0.9));
        gc.fillRect(0, 0, w, h);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        gc.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        gc.setFill(Color.rgb(255, 80, 80)); 
        gc.fillText("ERREUR CRITIQUE", w / 2, h / 2 - 50);

        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        gc.setFill(Color.WHITE);
        
        String message = "Type : " + e.getClass().getSimpleName() + "\n\n" +
                         (e.getMessage() != null ? e.getMessage() : "Pas de message d'erreur");

        gc.fillText(message, w / 2, h / 2 + 10);

        gc.setFont(Font.font("Arial", FontPosture.ITALIC, 12)); 
        gc.setFill(Color.LIGHTGRAY);
        gc.fillText("Veuillez redémarrer l'application.", w / 2, h / 2 + 80);
    }

    private void update() {

        if (gameMode == GameMode.LOCAL) {
            deplacerEquipeClavier(teams.get(0), z, s, q, d);
            deplacerEquipeClavier(teams.get(1), up, down, left, right);
        }

        if (gameMode == GameMode.VERSUS_IA) {
            updateIA();
        }

        HashMap<Equipe, ForkJoinTask<Gradient>> gradients = new HashMap<>();
        teams.forEach(it -> gradients.put(it, getTask(it)));
        forEachAsyncSync(particules, p -> p.agir(gradients.get(p.getEquipe()).join(), grilleOccupation));
    }

    private ForkJoinTask<Gradient> getTask(Equipe e) {
        return ForkJoinTask.adapt(() -> e.recalculerGradient(grilleOccupation)).fork();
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

    private void deplacerEquipeClavier(Equipe equipe, boolean haut, boolean bas, boolean gauche, boolean droite) {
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

        for (Vulnerable p : particules) {
            gc.setFill(p.getCouleurRendu());
            gc.fillRect(p.getPosition().getX() * SCALE, p.getPosition().getY() * SCALE, SCALE, SCALE);
        }

        for (Equipe t : teams) {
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
        
        Equipe iaTeam = teams.get(1);
        Equipe adversaire = teams.get(0);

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
