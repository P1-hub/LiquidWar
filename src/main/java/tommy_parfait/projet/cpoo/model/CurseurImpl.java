package tommy_parfait.projet.cpoo.model;

import tommy_parfait.projet.cpoo.elements.Curseur;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

public record CurseurImpl(double radius, Coordonnees centre) implements Curseur {

    /**
     * Savoir si des coordonnées sont dans le curseur
     * @param coords Les coordonnées à tester
     * @return {@code true} si elles sont dans le curseur, {@code false} sinon
     */
    public boolean estDedans(Coordonnees coords) {
        return coords.distance(centre) <= radius;
    }

    /**
     * Savoir si des coordonnées sont dans le curseur
     * @param x Coordonnées en x à tester
     * @param y Coordonnées en y à tester
     * @return {@code true} si elles sont dans le curseur, {@code false} sinon
     */
    public boolean estDedans(int x, int y) {
        return estDedans(Coordonnees.of(x, y));
    }

    public static Curseur builder(double radius, Coordonnees c) {
        return new CurseurImpl(radius, c);
    }

}
