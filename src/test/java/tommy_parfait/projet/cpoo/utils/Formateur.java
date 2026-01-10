package tommy_parfait.projet.cpoo.utils;

import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.Vulnerable;
import tommy_parfait.projet.cpoo.elements.GrilleJeu;

/**
 * Permet de formatter certains éléments pour les tests
 */
public class Formateur {
    private Formateur() {}

    /**
     * Renvoie un String correspondant à la grille fournie
     * @param grilleJeu La grille pour laquelle faire la représentation
     * @return Un String qui représente la grille, avec '.' pour null, 'X' pour les murs, et 'P' pour les eléments vulnérables
     */
    public static String formatGrille(GrilleJeu<Element> grilleJeu) {
        int taille = grilleJeu.getSize();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                Element e = grilleJeu.getCase(i, j);
                if (e == null) sb.append(".");
                else if (e.estMur()) sb.append("X");
                else if (e instanceof Vulnerable) sb.append("P");
                else sb.append(e);
            }
            sb.append("\n");
        }

        return sb.toString();
    }

}
