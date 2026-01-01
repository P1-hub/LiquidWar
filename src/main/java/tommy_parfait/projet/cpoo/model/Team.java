package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.grille.GrilleJeu;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Représente une équipe dans Liquid War
 * Gère sa couleur, son curseur cible et son propre gradient de distance
 */
public final class Team {
    
    private final String nom;
    private final Color couleur;
    private Curseur curseur;
    private Gradient gradient;
    private final Gradient.GradientBuilder builder;
    private final ReadWriteLock lock = new ReentrantReadWriteLock(true);
    private boolean aChange = true;

    /**
     * Initialise une équipe avec une couleur et une position de départ pour son curseur
     * @param nom Le nom de l'équipe.
     * @param couleur La couleur de base (saturée) des particules de l'équipe
     * @param positionInitiale La position de départ du curseur
     */
    public Team(String nom, Color couleur, Coordonnees positionInitiale, Gradient.GradientBuilder gradientBuilder) {
        this.nom = nom;
        this.couleur = couleur;
        this.curseur = new Curseur(15.0, positionInitiale);
        this.builder = gradientBuilder;
    }

    /**
     * Met à jour la position du curseur de l'équipe
     * @param nouvellePosition Les nouvelles coordonnées du curseur
     */
    public void mettreAJourCurseur(Coordonnees nouvellePosition) {
        try {
            lock.writeLock().lock();
            this.curseur = new Curseur(this.curseur.radius(), nouvellePosition);
            aChange = true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Recalcule le gradient de distance pour cette équipe en fonction de la position actuelle du curseur
     * @param grille La grille de jeu
     */
    public Gradient recalculerGradient(GrilleJeu<Element> grille) {
        if (!aChange) return gradient;

        try {
            lock.writeLock().lock();
            this.gradient = builder.build(grille, this.curseur);
            aChange = false;
            return gradient;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // Getters
    public String getNom() {
        return nom;
    }

    public Color getCouleur() {
        return couleur;
    }

    public Curseur getCurseur() {
        try {
            lock.readLock().lock();
            return curseur;
        } finally {
            lock.readLock().unlock();
        }
    }

    public Gradient getGradient() {
        try {
            lock.readLock().lock();
            return gradient;
        } finally {
            lock.readLock().unlock();
        }
    }
}
