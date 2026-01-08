package tommy_parfait.projet.cpoo.elements;

import javafx.scene.paint.Color;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

/**
 * Représente les factory nécessaire pour faire fonctionner le jeu LiquidWar
 * @see Gradient
 * @see GrilleJeu
 * @see Element
 * @see Equipe
 * @see Vulnerable
 */
public interface LiquidWarData {

    /**
     * Construit un Gradient à partir d'une grille et d'un curseur
     * @param g La grille de jeu
     * @param c Le curseur à partir duquel construire le gradient
     * @return Un gradient à partir de la grille & du curseur
     */
    Gradient gradientBuilder(GrilleJeu<Element> g, Curseur c);

    /**
     * Construit une grille de jeu à partir d'une taille
     * @param size La taille de la grille
     * @return Une grille de taille n
     */
    GrilleJeu<Element> gridBuilder(int size);

    /**
     * Construit un nouveau curseur
     * @param radius La longeur du rayon du curseur
     * @param c Le point au centre du curseur
     * @return Un curseur de centre c, et de rayon radius
     */
    Curseur curseurBuilder(double radius, Coordonnees c);

    /**
     * Construit une nouvelle équipe
     * @param nom Le nom de l'équipe
     * @param couleur La couleur de l'équipe
     * @param start Les coordonnées de départ de l'équipe
     * @param curseurBuilder Un supplier de curseurs
     * @param gradientBuilder Un supplier de gradients
     * @return Une équipe de nom nom, avec couleur couleur, démarrant aux coordonnées donnés
     */
    Equipe equipeBuilder(String nom, Color couleur, Coordonnees start, Curseur.CurseurBuilder curseurBuilder, Gradient.GradientBuilder gradientBuilder);

    /**
     * Construit une nouvelle équipe
     * @param nom Le nom de l'équipe
     * @param couleur La couleur de l'équipe
     * @param start Les coordonnées de départ de l'équipe
     * @return Une équipe de nom nom, avec couleur couleur, démarrant aux coordonnées donnés
     */
    default Equipe equipeBuilder(String nom, Color couleur, Coordonnees start) {
        return equipeBuilder(nom, couleur, start, this::curseurBuilder, this::gradientBuilder);
    }

    /**
     * Construit un nouvel élément vulnérable à partir de coordonnées et d'une équipe
     * @param c Coordonnées de départ de l'élément
     * @param e L'équipe à laquelle apartient l'élément
     * @return Un nouvel élément
     */
    Vulnerable vulnerableBuilder(Coordonnees c, Equipe e);

    /* Alias via la position en x & y */

    /**
     * Construit un nouvel élément vulnérable à partir de coordonnées et d'une équipe
     * @param x Coordonnées en x de départ de l'élément
     * @param y Coordonnées en y de départ de l'élément
     * @param e L'équipe à laquelle apartient l'élément
     * @return Un nouvel élément
     */
    default Vulnerable vulnerableBuilder(int x, int y, Equipe e) {
        return vulnerableBuilder(Coordonnees.of(x, y), e);
    }

    /**
     * Construit un nouveau curseur
     * @param radius La longeur du rayon du curseur
     * @param x Coordonnée en x du centre du curseur
     * @param y Coordonnée en y du centre du curseur
     * @return Un curseur de centre c, et de rayon radius
     */
    default Curseur curseurBuilder(double radius, int x, int y) {
        return curseurBuilder(radius, Coordonnees.of(x, y));
    }
}
