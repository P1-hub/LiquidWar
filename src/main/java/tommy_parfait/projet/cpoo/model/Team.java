package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.elements.Curseur;
import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente une équipe dans Liquid War
 * Gère sa couleur, son curseur cible et son propre gradient de distance
 */
public class Team {
    
    private final String nom;
    private final Color couleur;
    private Curseur curseur;
    private int[][] gradient;

    /**
     * Initialise une équipe avec une couleur et une position de départ pour son curseur
     * @param nom Le nom de l'équipe.
     * @param couleur La couleur de base (saturée) des particules de l'équipe
     * @param positionInitiale La position de départ du curseur
     */
    public Team(String nom, Color couleur, Coordonnees positionInitiale) {
        this.nom = nom;
        this.couleur = couleur;
        this.curseur = new Curseur(15.0, positionInitiale);
    }

    /**
     * Met à jour la position du curseur de l'équipe
     * @param nouvellePosition Les nouvelles coordonnées du curseur
     */
    public void mettreAJourCurseur(Coordonnees nouvellePosition) {
        this.curseur = new Curseur(this.curseur.radius(), nouvellePosition);
    }

    /**
     * Recalcule le gradient de distance pour cette équipe en fonction de la position actuelle du curseur
     * @param taillePlateau La taille de la grille de jeu
     */
    public void recalculerGradient(int taillePlateau) {
        this.gradient = Gradient.of(taillePlateau, this.curseur);
    }

    // Getters
    public String getNom() {
        return nom;
    }

    public Color getCouleur() {
        return couleur;
    }

    public Curseur getCurseur() {
        return curseur;
    }

    public int[][] getGradient() {
        return gradient;
    }
}
