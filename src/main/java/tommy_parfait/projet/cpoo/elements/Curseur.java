package tommy_parfait.projet.cpoo.elements;

import tommy_parfait.projet.cpoo.utils.Coordonnees;

/**
 * Représente le curseur d'une équipe
 */
public interface Curseur {

    /**
     * Retourne le diamètre du curseur
     * @return Le diamètre du curseur
     */
    double radius();

    /**
     * Savoir la position du centre du curseur
     * @return position du centre du curseur
     */
    Coordonnees centre();

    /**
     * Savoir si des coordonnées sont dans le curseur
     * @param x Coordonnée en x
     * @param y Coordonnée en y
     * @return {@code true} si les coordonnées sont dans le curseur, {@code false} sinon
     */
    boolean estDedans(int x, int y);

    /**
     * Savoir si des coordonnées sont dans le curseur
     * @param c Coordonnées
     * @return {@code true} si les coordonnées sont dans le curseur, {@code false} sinon
     */
    default boolean estDedans(Coordonnees c) {
        return estDedans(c.getX(), c.getY());
    }

    /**
     * Une interface pour construire des curseurs
     */
    @FunctionalInterface
    interface CurseurBuilder {
        Curseur build(double radius, Coordonnees c);
    }
}
