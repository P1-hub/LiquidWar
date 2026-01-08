package tommy_parfait.projet.cpoo.elements;

import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;
import tommy_parfait.projet.cpoo.utils.Pair;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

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
                double dmg = cible.recevoirDegats(particule.getTransferRatio(), particule.getEquipe());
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
            if (particule.getEnergie() <= particule.getMinEnergie()) return false;
            Element element = grille.getCase(particule.getPosition().decale(d));

            if (element instanceof Vulnerable ami && ami.getEnergie() < ami.getMaxEnergie()) {
                if (ami.getEquipe() != particule.getEquipe()) return false;
                double maxSoin = Math.min(particule.getTransferRatio(), particule.getEnergie() - particule.getMinEnergie());
                double valSoigne = ami.recevoirSoin(maxSoin);
                particule.recevoirDegats(valSoigne, particule.getEquipe());
                return true;
            }
            return false;
        }

        /**
         * Tente d'executer une action sur une liste de directions donnée
         * @param particule La particule sur laquelle executer l'action
         * @param directions La liste des directions possibles
         * @param grille La grille de jeu
         * @return Une direction pour laquelle l'action a été effectuée, ou {@code null} si aucune n'a pu être faite
         */
        private Direction execute(Vulnerable particule, Set<Direction> directions, GrilleJeu<Element> grille) {
            if (particule == null || directions == null) return null;
            int size = directions.size();
            if (size == 0) return null;

            Random r = new Random();
            int startingValue = r.nextInt(size);
            Direction[] d = directions.toArray(new Direction[0]);
            for (int i = 0; i < size; i++) {
                var direction = d[(i + startingValue) % size];
                if (this.execute(particule, direction, grille)) return direction;
            }

            return null;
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

            Direction mouvement = DEPLACEMENT.execute(p, mouvements.principale(), grille);
            if (mouvement != null) return Pair.of(DEPLACEMENT, mouvement);

            mouvement = DEPLACEMENT.execute(p, mouvements.bonne(), grille);
            if (mouvement != null) return Pair.of(DEPLACEMENT, mouvement);

            mouvement = DEPLACEMENT.execute(p, mouvements.acceptable(), grille);
            if (mouvement != null) return Pair.of(DEPLACEMENT, mouvement);

            mouvement = ATTAQUE.execute(p, mouvements.principale(), grille);
            if (mouvement != null) return Pair.of(ATTAQUE, mouvement);

            mouvement = ATTAQUE.execute(p, mouvements.bonne(), grille);
            if (mouvement != null) return Pair.of(ATTAQUE, mouvement);

            mouvement = SOIN.execute(p, mouvements.principale(), grille);
            if (mouvement != null) return Pair.of(SOIN, mouvement);

            return null;
        }
    }

}
