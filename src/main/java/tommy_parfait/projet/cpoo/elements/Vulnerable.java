package tommy_parfait.projet.cpoo.elements;

import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.grille.GrilleJeu;
import tommy_parfait.projet.cpoo.model.Team;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;
import tommy_parfait.projet.cpoo.utils.Pair;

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
     * Renvoie l'énergie maximale que l'élément peut avoir
     * @return l'énergie maximale que l'élément peut avoir
     */
    double getMaxEnergie();

    /**
     * Renvoie l'énergie transférée lors d'attaque / soins
     * @return l'énergie transférée lors d'attaque / soins
     */
    double getTransferRatio();

    /**
     * Renvoie l'énergie minimale que la particule peut avoir avant de mourir
     * @return l'énergie minimale que la particule peut avoir avant de mourir
     */
    double getMinEnergie();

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

    /**
     * Effectue une action en fonction du gradient / la grille de jeu
     * @param g Le gradient sur lequel se baser
     * @param grilleJeu La grille de jeu actuelle
     * @return Une paire (Action, direction) correspondant à l'action effectuée, et dans quelle direction elle a été faite
     */
    Pair<Action, Direction> agir(Gradient g, GrilleJeu<Element> grilleJeu);
}
