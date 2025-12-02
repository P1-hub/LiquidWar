package tommy_parfait.projet.cpoo.utils;

public final class Coordonnees extends Pair<Integer, Integer> {
    /**
     * Permet de créer les coordonnées numériques d'une case
     * @param x la coordonnée x
     * @param y la coordonnée y
     */
    public Coordonnees(int x, int y) {
        super(x, y);
    }

    /**
     * Permet de connaître la coordonnée x
     * @return la coordonnée x
     */
    public int getX(){
        return getFirst();
    }

    /**
     * Retourne la coordonnée y
     * @return La coordonnée y
     */
    public int getY() { return getSecond(); }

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
     * Retourne la distance entre 2 points
     * @param c Point avec lequel calculer la distance
     * @return Distance entre les deux points
     */
    public double distance(Coordonnees c) {
        return Math.sqrt(Math.pow(c.getX() - getX(), 2) + Math.pow(c.getY() - getY(), 2));
    }

    public static Coordonnees of(int x, int y) {
        return new Coordonnees(x, y);
    }
}

