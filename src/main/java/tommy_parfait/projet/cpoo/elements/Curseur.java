package tommy_parfait.projet.cpoo.elements;

import tommy_parfait.projet.cpoo.utils.Coordonnees;

public record Curseur(double radius, Coordonnees centre) {

    public boolean estDedans(Coordonnees coords) {
        return coords.distance(centre) <= radius;
    }

    public boolean estDedans(int x, int y) {
        return estDedans(Coordonnees.of(x, y));
    }

}
