package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.elements.Action;
import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.Vulnerable;
import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.grille.GrilleJeu;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;
import tommy_parfait.projet.cpoo.utils.Pair;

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
     * @param grille La grille contenant les autres particules
     * @return L'action effectuée par cette particule
     */
    public Pair<Action, Direction> agir(Gradient gradient, GrilleJeu<Element> grille) {
        Gradient.TripletMouvement directions = gradient.getTripletMouvement(position);
        Pair<Action, Direction> last = Action.TypeAction.executeAction(this, directions, grille);

        try {
            lock.writeLock().lock();
            if (last != null && last.getFirst() == Action.TypeAction.DEPLACEMENT) {
                position = position.decale(last.getSecond());
            }
            return last;
        } finally {
            lock.writeLock().unlock();
        }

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
    public double getMaxEnergie() { return ENERGIE_MAX; }

    @Override
    public double getTransferRatio() { return TRANSFERT_RATIO; }

    @Override
    public double getMinEnergie() { return ENERGIE_MIN; }

    @Override
    public boolean estMur() { return false; }
}
