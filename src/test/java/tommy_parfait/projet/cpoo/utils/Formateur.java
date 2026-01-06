package tommy_parfait.projet.cpoo.utils;

import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.Vulnerable;
import tommy_parfait.projet.cpoo.elements.GrilleJeu;

public class Formateur {
    private Formateur() {}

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
