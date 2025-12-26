package tommy_parfait.projet.cpoo.grille;

import tommy_parfait.projet.cpoo.utils.Coordonnees;

/**
 * Interface représentant la grille du jeu
 * @param <T> Le type des élements du jeu
 */
public interface GrilleJeu<T> {

    /**
     * Retourne le contenu de la case associée aux coordonnées fournies
     * @param x Coordonnée en x
     * @param y Coordonnée en y
     * @return Le contenu de la case, peut être {@code null}
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors de la grille
     */
    T getCase(int x, int y);

    /**
     * Change le contenu de la case aux coordonnées fournies
     * @param x Coordonnée en x de la case
     * @param y Coordonnée en y de la case
     * @param element L'élement avec lequel remplacer la case
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors de la grille
     */
    void setCase(int x, int y, T element);

    /**
     * Retourne la taille de la grille
     * @return La taille de la grille
     */
    int getSize();

    /**
     * Savoir si les coordonnées fournies sont dans la grille
     * @param x Coordonnées en x
     * @param y Coordonnées en y
     * @return {@code true} si les coordonnées sont dans la grille, {@code false} sinon
     */
    boolean estDedans(int x, int y);

    /**
     * Savoir si il y a un mur aux coordonnées fournies
     * @param x Coordonnées en x
     * @param y Coordonnées en y
     * @return {@code true} si l'élément aux coordonnés fournies est un mur, {@code false} sinon
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors de la grille
     */
    boolean estMur(int x, int y);

    /* Alias pour le type Coordonnées */

    /**
     * Retourne le contenu de la case associée aux coordonnées fournies
     * @param c Les coordonnées de la case
     * @return Le contenu de la case, peut être {@code null}
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors de la grille
     */
    default T getCase(Coordonnees c) { return getCase(c.getX(), c.getY()); }

    /**
     * Change le contenu de la case aux coordonnées fournies
     * @param c Coordonnées de la case
     * @param element L'élement avec lequel remplacer la case
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors de la grille
     */
    default void setCase(Coordonnees c, T element) { setCase(c.getX(), c.getY(), element); }

    /**
     * Savoir si les coordonnées fournies sont dans la grille
     * @param coords Les coordonnées à tester
     * @return {@code true} si les coordonnées sont dans la grille, {@code false} sinon
     */
    default boolean estDedans(Coordonnees coords) { return estDedans(coords.getX(), coords.getY()); }

    /**
     * Savoir si il y a un mur aux coordonnées fournies
     * @param coords Coordonnées de la case
     * @return {@code true} si l'élément aux coordonnés fournies est un mur, {@code false} sinon
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors de la grille
     */
    default boolean estMur(Coordonnees coords) { return estMur(coords.getX(), coords.getY()); }
}
