package tommy_parfait.projet.cpoo.gradient;

import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.grille.GrilleJeu;
import tommy_parfait.projet.cpoo.model.Curseur;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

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
     * Permet la création de gradients
     */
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
