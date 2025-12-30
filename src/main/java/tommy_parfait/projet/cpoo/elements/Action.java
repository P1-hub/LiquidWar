package tommy_parfait.projet.cpoo.elements;

import tommy_parfait.projet.cpoo.gradient.Gradient;
import tommy_parfait.projet.cpoo.grille.GrilleJeu;
import tommy_parfait.projet.cpoo.model.Particule;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;
import tommy_parfait.projet.cpoo.utils.Pair;

import static tommy_parfait.projet.cpoo.model.Particule.*;

public sealed interface Action {

    boolean execute(Particule particule, Direction d, GrilleJeu<Element> grille);

    enum TypeAction implements Action {

        DEPLACEMENT,
        ATTAQUE,
        SOIN;

        @Override
        public boolean execute(Particule particule, Direction d, GrilleJeu<Element> grille) {
            if (particule == null || d == null) return false;
            return switch(this) {
                case DEPLACEMENT -> deplacement(particule, d, grille);
                case ATTAQUE -> attaque(particule, d, grille);
                case SOIN -> soigne(particule, d, grille);
            };
        }

        private boolean deplacement(Particule particule, Direction d, GrilleJeu<Element> grille) {
            if (particule == null || d == null) return false;
            Coordonnees pos = particule.getPosition();
            Coordonnees nouv = pos.decale(d);
            return grille.deplace(pos, nouv, true);
        }

        private boolean attaque(Particule particule, Direction d, GrilleJeu<Element> grille) {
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

        private boolean soigne(Particule particule, Direction d, GrilleJeu<Element> grille) {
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

        public static Pair<Action, Direction> executeAction(Particule p, Gradient.TripletMouvement mouvements, GrilleJeu<Element> grille) {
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
