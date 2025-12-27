package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.Vulnerable;
import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.grille.GrilleJeu;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;

import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Représente une particule
 */
public final class Particule implements Vulnerable {
    
    private Coordonnees position;
    private Team equipe;
    private double energie;
    private final ReadWriteLock lock = new ReentrantReadWriteLock(true);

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
    public void agir(Gradient gradient, GrilleJeu<Element> grilleOccupation) {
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

    private boolean tenterDeplacement(Direction d, GrilleJeu<Element> grille) {
        if (d == null) return false;

        Coordonnees nouv = position.decale(d);
        if (grille.getCase(nouv) != null) return false;

        try {
            lock.writeLock().lock();
            grille.setCase(nouv, null);
            this.position = nouv;
            grille.setCase(nouv, this);
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    private boolean tenterAttaque(Direction d, GrilleJeu<Element> grille) {
        if (d == null) return false;
        Element cible = grille.getCase(position.decale(d));
        
        if (cible instanceof Vulnerable particule) {
            try {
                lock.writeLock().lock();
                if (particule.getEquipe() == equipe) return false;
                double dmg = particule.recevoirDegats(TRANSFERT_RATIO, this.equipe);
                this.energie = Math.min(ENERGIE_MAX, this.energie + dmg);
                return true;
            } finally {
                lock.writeLock().unlock();
            }
        }
        return false;
    }

    private boolean tenterTransfert(Direction d, GrilleJeu<Element> grille) {
        if (d == null) return false;
        if (this.energie <= ENERGIE_MIN) return false;
        Element ami = grille.getCase(position.decale(d));
        
        if (ami instanceof Vulnerable particule && particule.getEnergie() < ENERGIE_MAX) {
            try {
                lock.writeLock().lock();
                if (particule.getEquipe() != equipe) return false;
                double soigne = particule.recevoirSoin(TRANSFERT_RATIO);
                this.energie -= soigne;
                return true;
            } finally {
                lock.writeLock().unlock();
            }
        }
        return false;
    }

    @Override
    public double recevoirDegats(double montant, Team nouvelAssaillant) {
        if (montant < 0) return -recevoirSoin(-montant);

        try {
            lock.writeLock().lock();
            double montantActuel = Math.min(energie, montant);
            this.energie -= montantActuel;
            if (this.energie <= 0 && nouvelAssaillant != null) {
                this.equipe = nouvelAssaillant;
                this.energie = ENERGIE_MIN;
            }
            return montantActuel;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public double recevoirSoin(double montant) {
        if (montant < 0) return -recevoirDegats(-montant, null);

        try {
            lock.writeLock().lock();

            double montantActuel = Math.min(montant, ENERGIE_MAX - energie);
            this.energie += montantActuel;

            lock.writeLock().unlock();

            return montantActuel;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Calcule la couleur en fonction de l'énergie
     */
    public Color getCouleurRendu() {
        try {
            lock.readLock().lock();
            Color base = equipe.getCouleur();
            return base.deriveColor(0, 1.0, 0.5 + (energie * 0.5), 1.0);
        } finally {
            lock.readLock().unlock();
        }
    }

    // Getters
    public Coordonnees getPosition() {
        try {
            lock.readLock().lock();
            return position;
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Team getEquipe() {
        try {
            lock.readLock().lock();
            return equipe;
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public double getEnergie() {
        try {
            lock.readLock().lock();
            return energie;
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public boolean estMur() { return false; }
}
