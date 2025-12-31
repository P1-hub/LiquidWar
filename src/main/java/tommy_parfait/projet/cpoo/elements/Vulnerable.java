package tommy_parfait.projet.cpoo.elements;

import tommy_parfait.projet.cpoo.model.Team;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

/**
 * Représente les élements pouvant recevoir des dégats
 */
public interface Vulnerable extends Element {

    /**
     * Renvoie l'énergie actuelle de l'élément
     * @return L'énergie actuelle de l'élément
     */
    double getEnergie();

    /**
     * Recevoir des dégats de la part d'une équipe
     * @param montant La quantité de dégats reçu
     * @param nouvelAssaillant L'équipe d'où provient les dégats
     * @return La quantité de dégats subie (Peut être inferieure à montant si getEnergie() < montant)
     */
    double recevoirDegats(double montant, Team nouvelAssaillant);

    /**
     * Recevoir des soins
     * @param montant La quantité de soin reçu
     * @return La quantité de soins obtenue
     */
    double recevoirSoin(double montant);

    /**
     * Savoir l'équipe de l'élément
     * @return L'équipe de l'élément
     */
    Team getEquipe();

    /**
     * Retourne la position de l'élément
     * @return La position de l'élément
     */
    Coordonnees getPosition();
}
