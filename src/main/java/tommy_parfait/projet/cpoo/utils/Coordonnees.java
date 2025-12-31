package tommy_parfait.projet.cpoo.utils;

import java.util.Objects;

public final class Coordonnees {
    private final Pair<Integer, Integer> coords;

    /**
     * Permet de créer les coordonnées numériques d'une case
     * @param x la coordonnée x
     * @param y la coordonnée y
     */
    public Coordonnees(int x, int y) {
       coords = Pair.of(x, y);
    }

    /**
     * Permet de connaître la coordonnée x
     * @return la coordonnée x
     */
    public int getX(){
        return coords.getFirst();
    }

    /**
     * Retourne la coordonnée y
     * @return La coordonnée y
     */
    public int getY() {
        return coords.getSecond();
    }

    /**
     * Renvoie de nouvelles coordonées décalés des arguments données
     * @param dx Le décalage en x
     * @param dy Le décalage en y
     * @return Nouvelles coordonées de la forme (x + dx, y + dy)
     */
    public Coordonnees decale(int dx, int dy) {
        return new Coordonnees(getX() + dx, getY() + dy);
    }

    /**
     * Renvoie de nouvelles coordonées décalés des arguments données
     * @param c Les coordonnées de décalage
     * @return Nouvelles coordonées de la forme (x + c.x, y + c.y)
     */
    public Coordonnees decale(Pair<Integer, Integer> c) {
        return decale(c.getFirst(), c.getSecond());
    }

    /**
     * Renvoie de nouvelles coordonées décalés des arguments données
     * @param c Les coordonnées de décalage
     * @return Nouvelles coordonées de la forme (x + c.x, y + c.y)
     */
    public Coordonnees decale(Coordonnees c) {
        return decale(c.getX(), c.getY());
    }

    /**
     * Renvoie de nouvelles coordonnées après n déplacement vers la direction donnée
     * @param d La direction dans laquelle se déplacer
     * @param n Le nombre de déplacement à faire
     * @return Nouvelles coordonnées après n déplacement
     */
    public Coordonnees decale(Direction d, int n) {
        if (n < 0) throw new IllegalArgumentException(String.format("n doit être positif, et %d ne l'est pas", n));
        Coordonnees fin = this;
        for (int i = 0; i < n; i++) fin = fin.decale(d.dx, d.dy);
        return fin;
    }

    /**
     * Renvoie de nouvelles coordonnées après un déplacement vers la direction donnée
     * @param d La direction dans laquelle se déplacer
     * @return Nouvelles coordonnées après n déplacement
     */
    public Coordonnees decale(Direction d) { return decale(d, 1); }

    /**
     * Retourne la distance entre 2 points
     * @param c Point avec lequel calculer la distance
     * @return Distance entre les deux points
     */
    public double distance(Coordonnees c) {
        return Math.sqrt(Math.pow(c.getX() - getX(), 2) + Math.pow(c.getY() - getY(), 2));
    }

    /**
     * Crée de nouvelles coordonnées à partir d'un x et y
     * @param x Coordonnées en x
     * @param y Coordonnées en y
     * @return Coordonnées (x, y)
     */
    public static Coordonnees of(int x, int y) {
        return new Coordonnees(x, y);
    }

    @Override
    public String toString() {
        return String.format("(x = %d, y = %d)", coords.getFirst(), coords.getSecond());
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Coordonnees p)) return false;
        return coords.equals(p.coords);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coords);
    }
}

