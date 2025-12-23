package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.Vulnerable;
import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.gradient.GradientClassique;
import tommy_parfait.projet.cpoo.grille.Grille;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;

/**
 * Représente une particule
 */
public final class Particule implements Vulnerable {
    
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
    public void agir(Gradient gradient, Grille grilleOccupation) {
        int scoreActuel = gradient.getValeurGradient(position);

        Direction meilleureDir = null;
        Direction bonneDir = null;
        Direction acceptableDir = null;

        int minScore = Integer.MAX_VALUE;

        for (Direction d : Direction.values()) {
            Coordonnees prochain = position.decale(d.dx, d.dy);

            if (!grilleOccupation.estDedans(prochain) || gradient.getValeurGradient(prochain) == Integer.MIN_VALUE) {
                continue;
            }

            int scoreVoisin = gradient.getValeurGradient(prochain);

            if (scoreVoisin < minScore) {
                minScore = scoreVoisin;
                meilleureDir = d;
            }
            if (scoreVoisin < scoreActuel && (bonneDir == null || scoreVoisin < gradient.getValeurGradient(position.decale(bonneDir)))) {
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

    private boolean tenterDeplacement(Direction d, Grille grille) {
        if (d == null) return false;
        Coordonnees nouv = position.decale(d);
        
        if (grille.getCase(nouv) == null) {
            grille.setCase(nouv, null);
            this.position = nouv;
            grille.setCase(nouv, this);
            return true;
        }
        return false;
    }

    private boolean tenterAttaque(Direction d, Grille grille) {
        if (d == null) return false;
        Element cible = grille.getCase(position.decale(d));
        
        if (cible instanceof Vulnerable particule) {
            if (particule.getEquipe() == equipe) return false;
            double dmg = particule.recevoirDegats(TRANSFERT_RATIO, this.equipe);
            this.energie = Math.min(ENERGIE_MAX, this.energie + dmg);
            return true;
        }
        return false;
    }

    private boolean tenterTransfert(Direction d, Grille grille) {
        if (d == null) return false;
        Element ami = grille.getCase(position.decale(d));
        
        if (ami instanceof Vulnerable particule) {
            if (this.energie > ENERGIE_MIN && particule.getEnergie() < ENERGIE_MAX) {
                if (particule.getEquipe() != equipe) return false;
                double soigne = particule.recevoirSoin(TRANSFERT_RATIO);
                this.energie -= soigne;
                return true;
            }
        }
        return false;
    }

    @Override
    public double recevoirDegats(double montant, Team nouvelAssaillant) {
        if (montant < 0) return -recevoirSoin(-montant);

        double montantActuel = Math.min(energie, montant);
        this.energie -= montantActuel;
        if (this.energie <= 0 && nouvelAssaillant != null) {
            this.equipe = nouvelAssaillant;
            this.energie = ENERGIE_MIN;
        }

        return montantActuel;
    }

    @Override
    public double recevoirSoin(double montant) {
        if (montant < 0) return -recevoirDegats(-montant, null);

        double montantActuel = Math.min(montant, ENERGIE_MAX - energie);
        this.energie += montantActuel;

        return montantActuel;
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

    @Override
    public boolean estMur() { return false; }
}
