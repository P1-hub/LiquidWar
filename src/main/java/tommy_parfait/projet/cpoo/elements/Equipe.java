package tommy_parfait.projet.cpoo.elements;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

/**
 * Représente une équipe du jeu
 */
public interface Equipe {

    /**
     * Met à jour la position du curseur selon les coordonnées donnés
     * @param c Les coordonnés du centre du nouveau curseur
     */
    void mettreAJourCurseur(Coordonnees c);

    /**
     * Recalcule un gradient à partir d'une grille de jeu et de la position du curseur actuel
     * @param grilleJeu La grille du jeu
     */
    Gradient recalculerGradient(GrilleJeu<Element> grilleJeu);

    /**
     * Retourne le nom de l'équipe
     * @return Le nom de l'équipe
     */
    String getNom();

    /**
     * Retourne le gradient actuel associé à cette équipe
     * @return Le gradient actuel associé à cette équipe
     */
    Gradient getGradient();

    /**
     * Retourne le curseur de cette équipe
     * @return Le curseur de cette équipe
     */
    Curseur getCurseur();

    /**
     * Retourne la couleur de cette équipe (saturée)
     * @return La couleur de l'équipe
     */
    Color getCouleur();

    /**
     * Met à jour la position du curseur selon les coordonnées donnés
     * @param x La coordonnée en x du centre du nouveau curseur
     * @param y La coordonnée en y du centre du nouveau curseur
     */
    default void mettreAJourCurseur(int x, int y) { mettreAJourCurseur(Coordonnees.of(x, y)); }

    @FunctionalInterface
    interface EquipeBuilder {
        Equipe build(String nom, Color couleur, Coordonnees start, Curseur.CurseurBuilder curseur, Gradient.GradientBuilder gradient);
    }
}
