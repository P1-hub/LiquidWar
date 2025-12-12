package tommy_parfait.projet.cpoo.elements;

import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;

public final class Cellule {
    private static final double VIE_DEPART = 100.0;

    private Coordonnees coords;
    private double vie = VIE_DEPART;

    public Cellule(Coordonnees coords) {
        this.coords = coords;
    }

    public Coordonnees getCoords() {
        return coords;
    }

    /**
     * Déplace une cellule d'une case dans une direction
     * @param d La direction dans laquelle se déplacer
     * @return Les nouvelles coordonnées après déplacement
     */
    public Coordonnees appliqueDeplacement(Direction d) {
        coords = coords.decale(d.dx, d.dy);
        return coords;
    }

    /**
     * Renvoie la direction dans laquelle cette cellule va se déplacer
     * @param g Le gradiant sur lequel se baser
     * @return La direction pour le déplacement, ou {@code null} si elle ne se déplace pas
     */
    public Direction prochainMouvement(Gradient g) {
        int actuel = g.getValeurGradient(coords);
        Direction min = null;
        int gradMin = actuel;
        for (Direction d : Direction.values()) {
            Coordonnees prochain = coords.decale(d.dx, d.dy);

            if (g.getValeurGradient(prochain) < gradMin) {
                gradMin = g.getValeurGradient(prochain);
                min = d;
            }
        }

        return min;
    }

}
