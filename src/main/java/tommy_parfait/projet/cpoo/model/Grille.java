package tommy_parfait.projet.cpoo.model;

import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

/**
 * Classe représentant la grille du jeu
 */
public final class Grille {
    private final int size;
    private final Element[][] grille;

    /**
     * Crée une nouvelle grille d'éléments
     * @param size La taille de la grille
     */
    public Grille(int size) {
        this.size = size;
        grille = new Element[size][size];
    }

    /**
     * Retourne le contenu de la case associée aux coordonnées fournies
     * @param x Coordonnée en x
     * @param y Coordonnée en y
     * @return Le contenu de la case, peut être {@code null}
     */
    public Element getCase(int x, int y) { return grille[y][x]; }

    /**
     * Retourne le contenu de la case associée aux coordonnées fournies
     * @param c Les coordonnées de la case
     * @return Le contenu de la case, peut être {@code null}
     */
    public Element getCase(Coordonnees c) { return getCase(c.getX(), c.getY()); }

    /**
     * Change le contenu de la case aux coordonnées fournies
     * @param x Coordonnée en x de la case
     * @param y Coordonnée en y de la case
     * @param element L'élement avec lequel remplacer la case
     */
    public void setCase(int x, int y, Element element) {
        grille[y][x] = element;
    }

    /**
     * Change le contenu de la case aux coordonnées fournies
     * @param c Coordonnées de la case
     * @param element L'élement avec lequel remplacer la case
     */
    public void setCase(Coordonnees c, Element element) {
        setCase(c.getX(), c.getY(), element);
    }

    /**
     * Retourne la taille de la grille
     * @return La taille de la grille
     */
    public int getSize() {
        return size;
    }

    /**
     * Savoir si il y a un mur aux coordonnées fournies
     * @param x Coordonnées en x
     * @param y Coordonnées en y
     * @return {@code true} si l'élément aux coordonnés fournies est un mur, {@code false} sinon
     */
    public boolean estMur(int x, int y) {
        Element element = getCase(x, y);
        return element != null && element.estMur();
    }

    /**
     * Savoir si les coordonnées fournies sont dans la grille
     * @param x Coordonnées en x
     * @param y Coordonnées en y
     * @return {@code true} si les coordonnées sont dans la grille, {@code false} sinon
     */
    public boolean estDedans(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }

    /**
     * Savoir si les coordonnées fournies sont dans la grille
     * @param coords Les coordonnées à tester
     * @return {@code true} si les coordonnées sont dans la grille, {@code false} sinon
     */
    public boolean estDedans(Coordonnees coords) {
        return estDedans(coords.getX(), coords.getY());
    }
}
