package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente une particule
 */
public class Particule {
    
    private Coordonnees position;
    private Team equipe;
    private double energie;

    public static final double ENERGIE_MAX = 1.0;
    public static final double ENERGIE_MIN = 0.1;
    public static final double TRANSFERT_RATIO = 0.05;

    public Particule(Coordonnees position, Team equipe) {
        this.position = position;
        this.equipe = equipe;
        this.energie = ENERGIE_MAX;
    }

    /**
     * Calcule la prochaine action de la particule selon les 7 priorités
     * @param gradient Le gradient de distance de l'équipe actuelle
     * @param grilleOccupation La grille contenant les autres particules
     */
    public void agir(int[][] gradient, Particule[][] grilleOccupation) {
        int x = position.getX();
        int y = position.getY();
        int scoreActuel = gradient[x][y];

        Direction meilleureDir = null;
        Direction bonneDir = null;
        Direction acceptableDir = null;

        int minScore = Integer.MAX_VALUE;

        for (Direction d : Direction.values()) {
            int nx = x + d.dx;
            int ny = y + d.dy;

            if (nx < 0 || nx >= gradient.length || ny < 0 || ny >= gradient[0].length || gradient[nx][ny] == -1) {
                continue;
            }

            int scoreVoisin = gradient[nx][ny];

            if (scoreVoisin < minScore) {
                minScore = scoreVoisin;
                meilleureDir = d;
            }
            if (scoreVoisin < scoreActuel && (bonneDir == null || scoreVoisin < gradient[x + bonneDir.dx][y + bonneDir.dy])) {
                bonneDir = d;
            }
            if (scoreVoisin == scoreActuel) {
                acceptableDir = d;
            }
        }

        if (tenterDeplacement(meilleureDir, grilleOccupation)) return;
        if (tenterDeplacement(bonneDir, grilleOccupation)) return;
        if (tenterDeplacement(acceptableDir, grilleOccupation)) return;
        if (tenterAttaque(meilleureDir, grilleOccupation)) return;
        if (tenterAttaque(bonneDir, grilleOccupation)) return;
        if (tenterTransfert(meilleureDir, grilleOccupation)) return;

    }

    private boolean tenterDeplacement(Direction d, Particule[][] grille) {
        if (d == null) return false;
        int nx = position.getX() + d.dx;
        int ny = position.getY() + d.dy;
        
        if (grille[nx][ny] == null) {
            grille[position.getX()][position.getY()] = null;
            this.position = Coordonnees.of(nx, ny);
            grille[nx][ny] = this;
            return true;
        }
        return false;
    }

    private boolean tenterAttaque(Direction d, Particule[][] grille) {
        if (d == null) return false;
        Particule cible = grille[position.getX() + d.dx][position.getY() + d.dy];
        
        if (cible != null && cible.equipe != this.equipe) {
            cible.recevoirDegats(TRANSFERT_RATIO, this.equipe);
            this.energie = Math.min(ENERGIE_MAX, this.energie + TRANSFERT_RATIO);
            return true;
        }
        return false;
    }

    private boolean tenterTransfert(Direction d, Particule[][] grille) {
        if (d == null) return false;
        Particule ami = grille[position.getX() + d.dx][position.getY() + d.dy];
        
        if (ami != null && ami.equipe == this.equipe) {
            if (this.energie > ENERGIE_MIN && ami.energie < ENERGIE_MAX) {
                this.energie -= TRANSFERT_RATIO;
                ami.energie = Math.min(ENERGIE_MAX, ami.energie + TRANSFERT_RATIO);
                return true;
            }
        }
        return false;
    }

    public void recevoirDegats(double montant, Team nouvelAssaillant) {
        this.energie -= montant;
        if (this.energie <= 0) {
            this.equipe = nouvelAssaillant;
            this.energie = ENERGIE_MIN;
        }
    }

    /**
     * Calcule la couleur en fonction de l'énergie
     */
    public Color getCouleurRendu() {
        Color base = equipe.getCouleur();
        return base.deriveColor(0, 1.0, 0.5 + (energie * 0.5), 1.0);
    }

    // Getters
    public Coordonnees getPosition() { return position; }
    public Team getEquipe() { return equipe; }
    public double getEnergie() { return energie; }
}
