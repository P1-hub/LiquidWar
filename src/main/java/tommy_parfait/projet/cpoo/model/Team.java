package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.elements.*;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Représente une équipe dans Liquid War
 * Gère sa couleur, son curseur cible et son propre gradient de distance
 */
public final class Team implements Equipe {

    private static final double radius = 15;
    private final String nom;
    private final Color couleur;
    private Curseur curseur;
    private Gradient gradient;
    private final Gradient.GradientBuilder gradientBuilder;
    private final Curseur.CurseurBuilder curseurBuilder;
    private final ReadWriteLock lock = new ReentrantReadWriteLock(true);
    private boolean aChange = true;

    /**
     * Initialise une équipe avec une couleur et une position de départ pour son curseur
     * @param nom Le nom de l'équipe.
     * @param couleur La couleur de base (saturée) des particules de l'équipe
     * @param positionInitiale La position de départ du curseur
     */
    public Team(String nom, Color couleur, Coordonnees positionInitiale, Curseur.CurseurBuilder curseurBuilder, Gradient.GradientBuilder gradientBuilder) {
        this.nom = nom;
        this.couleur = couleur;
        this.gradientBuilder = gradientBuilder;
        this.curseurBuilder = curseurBuilder;

        this.curseur = curseurBuilder.build(radius, positionInitiale);
    }

    @Override
    public void mettreAJourCurseur(Coordonnees nouvellePosition) {
        try {
            lock.writeLock().lock();
            this.curseur = curseurBuilder.build(radius, nouvellePosition);
            aChange = true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public Gradient recalculerGradient(GrilleJeu<Element> grille) {
        if (!aChange) return gradient;

        try {
            lock.writeLock().lock();
            this.gradient = gradientBuilder.build(grille, this.curseur);
            aChange = false;
            return gradient;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // Getters
    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public Color getCouleur() {
        return couleur;
    }

    @Override
    public Curseur getCurseur() {
        try {
            lock.readLock().lock();
            return curseur;
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Gradient getGradient() {
        try {
            lock.readLock().lock();
            return gradient;
        } finally {
            lock.readLock().unlock();
        }
    }

    public static Equipe build(String nom, Color couleur, Coordonnees positionInitiale, Curseur.CurseurBuilder curseurBuilder, Gradient.GradientBuilder gradientBuilder) {
        return new Team(nom, couleur, positionInitiale, curseurBuilder, gradientBuilder);
    }
}
