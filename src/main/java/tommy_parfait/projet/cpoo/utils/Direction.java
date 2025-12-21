package tommy_parfait.projet.cpoo.utils;

/**
 * Une énumération représentant différents mouvements
 */
public enum Direction {
    HAUT(0, -1),
    BAS(0, 1),
    GAUCHE(-1, 0),
    DROITE(1, 0);

    public final int dx, dy;

    /**
     * Crée un nouveau type de mouvement
     * @param dx Changement en x
     * @param dy Changement en y
     */
    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Fait un déplacement dans la direction du mouvement
     * @param coords Les coordonnées
     * @return Coordonnées après un déplacement dans la direction donnée
     */
    public Coordonnees deplace(Coordonnees coords) {
        return coords.decale(this);
    }
}

