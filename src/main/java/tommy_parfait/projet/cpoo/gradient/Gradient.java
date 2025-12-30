package tommy_parfait.projet.cpoo.gradient;

import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.grille.GrilleJeu;
import tommy_parfait.projet.cpoo.model.Curseur;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;

public interface Gradient {

    /**
     * Renvoie la valeur du gradiant des coordonnées fournies
     * @param x La valeur en x
     * @param y La valeur en y
     * @return La valeur du gradiant aux coordonnées fournies
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors du tableau
     */
    int getValeurGradient(int x, int y);

    /**
     * Savoir si des coordonnées sont dans les limites du tableau
     * @param x Coordonnée x à tester
     * @param y Coordonnée y à tester
     * @return {@code true} si les coordonnées sont dans le tableau, {@code false} sinon
     */
    boolean isWithinBounds(int x, int y);

    /**
     * Renvoie la valeur du gradiant des coordonnées fournies
     * @param coords Les coordonnées
     * @return La valeur du gradiant aux coordonnées fournies
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors du tableau
     */
    default int getValeurGradient(Coordonnees coords) {
        return getValeurGradient(coords.getX(), coords.getY());
    }

    /**
     * Savoir si des coordonnées sont dans les limites du tableau
     * @param coords Les coordonnées
     * @return {@code true} si les coordonnées sont dans le tableau, {@code false} sinon
     */
    default boolean isWithinBounds(Coordonnees coords) {
        return isWithinBounds(coords.getX(), coords.getY());
    }

    /**
     * Retourne un triplet de directions selon les règles du jeu
     * @param coords Les coordonnées de départ
     * @return Un TripletMouvement calculés à partir du gradient actuel et des coordonnées de départ
     * @see TripletMouvement
     */
    default TripletMouvement getTripletMouvement(Coordonnees coords) {
        int scoreActuel = getValeurGradient(coords);

        Direction principaleDir = null;
        Direction bonneDir = null;
        Direction acceptableDir = null;

        for (Direction d : Direction.values()) {
            Coordonnees prochain = coords.decale(d);

            if (!isWithinBounds(prochain) || getValeurGradient(prochain) == Integer.MIN_VALUE) {
                continue;
            }

            if (principaleDir != null && bonneDir != null && acceptableDir != null) break;

            int scoreVoisin = getValeurGradient(prochain);

            if (principaleDir == null && scoreVoisin == 0) {
                principaleDir = d;
            }

            if (bonneDir == null && scoreVoisin < scoreActuel) {
                bonneDir = d;
            }

            if (acceptableDir == null && scoreVoisin == scoreActuel) {
                acceptableDir = d;
            }
        }

        return new TripletMouvement(principaleDir, bonneDir, acceptableDir);
    }

    /**
     * Représente un triplet de directions de qualité différentes<br>
     * <b>Les valeurs peuvent être {@code null}</b>
     * @param principale Direction vers laquelle la valeur du gradient est 0
     * @param bonne Direction vers laquelle la valeur du gradient est inférieure à la valeur actuelle
     * @param acceptable Direction vers laquelle la valeur du gradient est égale à la valeur actuelle
     *
     */
    record TripletMouvement(Direction principale, Direction bonne, Direction acceptable) {}

    /**
     * Permet la création de gradients
     */
    @FunctionalInterface
    interface GradientBuilder {

        /**
         * Crée et calcule un gradiant à partir d'un curseur donné
         * @param g La grille sur laquelle se baser
         * @param c Le curseur à partir duquel calculer
         * @return Le gradiant associé
         */
        Gradient build(GrilleJeu<Element> g, Curseur c);
    }
}
