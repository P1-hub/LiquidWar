package tommy_parfait.projet.cpoo.elements;

import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.grille.GrilleJeu;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;
import tommy_parfait.projet.cpoo.utils.Pair;

import static tommy_parfait.projet.cpoo.model.Particule.*;

/**
 * Représente une action qu'un element vulnérable peut faire
 */
public sealed interface Action {

    /**
     * Execute l'action sur un vulnérable donné
     * @param particule L'élément vulnérable sur lequel faire l'action
     * @param d La direction dans laquelle faire l'action
     * @param grille La grille de jeu
     * @return {@code true} si l'action a été effectuée, {@code false} sinon
     */
    boolean execute(Vulnerable particule, Direction d, GrilleJeu<Element> grille);

    /**
     * Actions possibles par les particules
     */
    enum TypeAction implements Action {

        DEPLACEMENT,
        ATTAQUE,
        SOIN;

        @Override
        public boolean execute(Vulnerable particule, Direction d, GrilleJeu<Element> grille) {
            if (particule == null || d == null) return false;
            return switch(this) {
                case DEPLACEMENT -> deplacement(particule, d, grille);
                case ATTAQUE -> attaque(particule, d, grille);
                case SOIN -> soigne(particule, d, grille);
            };
        }

        /**
         * Déplacement d'une particule dans une direction
         * @param particule L'élément vulnérable sur lequel faire l'action
         * @param d La direction dans laquelle faire l'action
         * @param grille La grille de jeu
         * @return {@code true} si l'action a été effectuée, {@code false} sinon
         */
        private boolean deplacement(Vulnerable particule, Direction d, GrilleJeu<Element> grille) {
            if (particule == null || d == null) return false;
            Coordonnees pos = particule.getPosition();
            Coordonnees nouv = pos.decale(d);
            return grille.deplace(pos, nouv, true);
        }

        /**
         * Attaque d'une particule ennemie dans une direction donnée
         * @param particule L'élément vulnérable sur lequel faire l'action
         * @param d La direction dans laquelle faire l'action
         * @param grille La grille de jeu
         * @return {@code true} si l'action a été effectuée, {@code false} sinon
         */
        private boolean attaque(Vulnerable particule, Direction d, GrilleJeu<Element> grille) {
            if (particule == null || d == null) return false;
            Element element = grille.getCase(particule.getPosition().decale(d));

            if (element instanceof Vulnerable cible) {
                if (cible.getEquipe() == particule.getEquipe()) return false;
                double dmg = cible.recevoirDegats(TRANSFERT_RATIO, particule.getEquipe());
                particule.recevoirSoin(dmg);
                return true;
            }
            return false;
        }

        /**
         * Soin d'une particule alié dans une direction donnée
         * @param particule L'élément vulnérable sur lequel faire l'action
         * @param d La direction dans laquelle faire l'action
         * @param grille La grille de jeu
         * @return {@code true} si l'action a été effectuée, {@code false} sinon
         */
        private boolean soigne(Vulnerable particule, Direction d, GrilleJeu<Element> grille) {
            if (particule == null || d == null) return false;
            if (particule.getEnergie() <= ENERGIE_MIN) return false;
            Element element = grille.getCase(particule.getPosition().decale(d));

            if (element instanceof Vulnerable ami && particule.getEnergie() < ENERGIE_MAX) {
                if (ami.getEquipe() != particule.getEquipe()) return false;
                double valSoigne = ami.recevoirSoin(TRANSFERT_RATIO);
                particule.recevoirDegats(valSoigne, particule.getEquipe());
                return true;
            }
            return false;
        }

        /**
         * Execute une action selon les règles de LiquidWar
         * @param p L'élément vulnérable sur lequel faire l'action
         * @param mouvements Représente les différents déplacements possibles
         * @param grille La grille de jeu
         * @return Une paire (Action, Direction) représentant l'action qui a été effectuée, ou {@code null} si aucune n'a été faite
         * @see Gradient.TripletMouvement
         * @see Action
         */
        public static Pair<Action, Direction> executeAction(Vulnerable p, Gradient.TripletMouvement mouvements, GrilleJeu<Element> grille) {
            if (mouvements == null) return null;

            if (DEPLACEMENT.execute(p, mouvements.principale(), grille)) return Pair.of(DEPLACEMENT, mouvements.principale());
            if (DEPLACEMENT.execute(p, mouvements.bonne(), grille)) return Pair.of(DEPLACEMENT, mouvements.bonne());
            if (DEPLACEMENT.execute(p, mouvements.acceptable(), grille)) return Pair.of(DEPLACEMENT, mouvements.acceptable());

            if (ATTAQUE.execute(p, mouvements.principale(), grille)) return Pair.of(ATTAQUE, mouvements.principale());
            if (ATTAQUE.execute(p, mouvements.bonne(), grille)) return Pair.of(ATTAQUE, mouvements.bonne());

            if (SOIN.execute(p, mouvements.principale(), grille)) return Pair.of(SOIN, mouvements.principale());

            return null;
        }
    }

}
