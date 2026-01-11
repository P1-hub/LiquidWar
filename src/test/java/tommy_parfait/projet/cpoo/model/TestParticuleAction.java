package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import tommy_parfait.projet.cpoo.elements.Action;
import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.Vulnerable;
import tommy_parfait.projet.cpoo.elements.Gradient;
import tommy_parfait.projet.cpoo.grille.GrilleImpl;
import tommy_parfait.projet.cpoo.elements.GrilleJeu;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;
import tommy_parfait.projet.cpoo.utils.Pair;

import java.util.Random;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static tommy_parfait.projet.cpoo.utils.Formateur.formatGrille;

/**
 * Des tests sur les différentes actions des éléments vulnérable
 */
public class TestParticuleAction {
    private static final int nbtests = 200;
    private final Team equipe = new Team("Test", Color.GREEN, Coordonnees.of(0, 0), CurseurImpl::new, null);
    private final Team equipe2 = new Team("Test2", Color.GREEN, Coordonnees.of(0, 0), CurseurImpl::new,null);
    private final Function<Integer, GrilleJeu<Element>> gridBuilder = GrilleImpl::new;
    private final Vulnerable.VulnerableBuilder builder = Particule::new;

    /**
     * Crée un élément vulnérable aux coordonnées données, et le place dans la grille de jeu
     * @param coords Les coordonnées de l'élément
     * @param grilleJeu La grille sur laquelle placer la particule
     * @param t L'équipe l'élément
     * @return Un élément vulnérable aux coordonnées données
     */
    private Vulnerable getParticule(Coordonnees coords, GrilleJeu<Element> grilleJeu, Team t) {
        Vulnerable p = builder.build(coords, t);
        if (grilleJeu != null) grilleJeu.setCase(coords, p);
        return p;
    }

    /**
     * Bloque toutes les cases autour de c dans la grille donnée par des murs sauf dans la direction d
     * @param grille La grille dans laquelle placer les murs
     * @param c Les coordonnées autour duquel il faut bloquer
     * @param d La direction à ne pas bloquer, peut être {@code null}
     */
    private void bloqueSaufDirection(GrilleJeu<Element> grille, Coordonnees c, Direction d) {
        for (Direction dir : Direction.values()) {
            if (dir == d) continue;
            Coordonnees coords = c.decale(dir);
            if (!grille.estDedans(coords)) continue;

            grille.setCase(coords, Element.MUR);
        }
    }

    /**
     * Renvoie une direction aléatoire autour des coordonnées c (qui reste dans la grille)
     * @param coords Les coordonnées depuis laquelle il faut choisir la direction
     * @param grilleJeu La grille de jeu
     * @return Une direction a coté de coords, ou {@code null} s'il en existe pas
     */
    private Direction getRandomDirection(Coordonnees coords, GrilleJeu<Element> grilleJeu) {
        Random r = new Random();
        int dirLen = Direction.values().length;
        int startingInt = r.nextInt(dirLen);

        for (int i = 0; i < dirLen; i++) {
            Direction dir = Direction.values()[(startingInt + i) % dirLen];
            if (grilleJeu.estDedans(coords.decale(dir))) return dir;
        }

        return null;
    }

    /**
     * Crée une configuration de test avec 2 particules côte à côte
     * @param grilleJeu La grille de jeu
     * @param gradient Le gradient qui a été calculé à partir d'une position aléatoire
     * @param p1 Premier élément vulnérable
     * @param p2 Premier élément vulnérable
     * @param dir La direction vers laquelle p2 a été placée comparée à p1, ou la direction restée vide si {@code p2 == null}
     */
    private record TestConfig(GrilleJeu<Element> grilleJeu, Gradient gradient, Vulnerable p1, Vulnerable p2, Direction dir) {}

    /**
     * Renvoie une configuration de test avec 2 particules côte à côte
     * @param tailleGrille Taille de la grille à créer
     * @param spawnJ2 Si on doit avoir deux joueurs dans la grille
     * @param memeEquipe Si les deux particules devraient être dans la même équipe ou non, n'a aucune importance si spawnJ2 vaut false
     * @return Une configuration de test, ou {@code null} s'il n'y a aucune position adjacente dans la grille
     * @see TestConfig
     */
    private TestConfig getTestConfig(int tailleGrille, boolean spawnJ2, boolean memeEquipe) {
        Random r = new Random();
        GrilleJeu<Element> grille = gridBuilder.apply(tailleGrille);
        Gradient g = GradientCoords.of(grille, r.nextInt(tailleGrille), r.nextInt(tailleGrille));

        // Place deux particules côtes à côtes dans une direction aléatoire
        Coordonnees startingCoords = Coordonnees.of(r.nextInt(tailleGrille), r.nextInt(tailleGrille));
        Direction aTester = getRandomDirection(startingCoords, grille);
        if (aTester == null) return null;

        Coordonnees p2Coords = startingCoords.decale(aTester);
        bloqueSaufDirection(grille, startingCoords, aTester);

        Vulnerable p1 = getParticule(startingCoords, grille, equipe);
        p1.recevoirDegats(p1.getMaxEnergie() / 2, null);

        Vulnerable p2;
        if (spawnJ2) {
            p2 = getParticule(p2Coords, grille, (memeEquipe) ? equipe : equipe2);
            p2.recevoirDegats(p2.getMaxEnergie() / 2, null);
        } else {
            p2 = null;
        }

        return new TestConfig(grille, g, p1, p2, aTester);
    }

    /**
     * Teste le déplacement d'une particule dans une direction principale
     */
    @Test
    public void testDeplacement() {
        for (int i = 0; i < nbtests; i++) {
            TestConfig config = getTestConfig(10, false, true);
            if (config == null) continue;

            Vulnerable p = config.p1;
            Coordonnees start = p.getPosition();
            Direction aTester = config.dir;
            GrilleJeu<Element> grille = config.grilleJeu;

            Gradient.TripletMouvement mouvements = config.gradient.getTripletMouvement(config.p1.getPosition());
            Pair<Action, Direction> pair = p.agir(config.gradient, config.grilleJeu);

            assertEquals(p, grille.getCase(p.getPosition()));
            if (mouvements.principale().contains(aTester) || mouvements.bonne().contains(aTester) || mouvements.acceptable().contains(aTester))  {
                assertNotNull(pair);
                assertEquals(Action.TypeAction.DEPLACEMENT, pair.getFirst());
                assertEquals(aTester, pair.getSecond());
                assertEquals(p, grille.getCase(start.decale(aTester)));
            } else {
                assertNull(pair);
                assertEquals(start, p.getPosition());
            }

        }
    }

    /**
     * Teste le soin d'un élément vulnérable vers un élément alié
     */
    @Test
    public void testSoin() {
        for (int i = 0; i < nbtests; i++) {
            TestConfig config = getTestConfig(10, true, true);
            if (config == null) continue;

            Vulnerable p1 = config.p1;
            Vulnerable p2 = config.p2;
            double vieP1Avant = p1.getEnergie();
            double vieP2Avant = p2.getEnergie();

            Pair<Action, Direction> pair = p1.agir(config.gradient, config.grilleJeu);
            Gradient.TripletMouvement mouvements = config.gradient.getTripletMouvement(config.p1.getPosition());

            // Si direction principale ne contient PAS la direction testée, alors on devrait avoir null
            if (!mouvements.principale().contains(config.dir)) {
                assertNull(pair, "p1.agir() devrait être null, car aucune action est possible\n" + formatGrille(config.grilleJeu));
                assertEquals(vieP1Avant, p1.getEnergie(), 0.00001);
                assertEquals(vieP2Avant, p2.getEnergie(), 0.00001);
            } else {
                assertNotNull(pair, "p1.agir() ne devrait pas être null, il y a un coéquipier à soigner dans une direction principale\n" + formatGrille(config.grilleJeu));
                assertEquals(Action.TypeAction.SOIN, pair.getFirst());
                assertEquals(config.dir, pair.getSecond());
                // On évite de de soigner en dessous de la valeur minimale de vie
                double maxValeurSoignee = Math.min(p1.getTransferRatio(), p1.getEnergie() - p1.getMinEnergie());

                // Et on ne soigne pas au dessus de energieMax de l'autre particule
                double valeurSoignee = Math.min(maxValeurSoignee, p2.getMaxEnergie() - p2.getEnergie());

                assertEquals(Math.max(vieP1Avant - valeurSoignee, p1.getMinEnergie()), p1.getEnergie(), 0.00001);
                assertEquals(Math.min(vieP2Avant + valeurSoignee, p2.getMaxEnergie()), p2.getEnergie(), 0.00001);
            }
        }
    }

    /**
     * Teste l'attaque d'un élément vulnérable vers un élément ennemi
     */
    @Test
    public void testAttaque() {
        Random r = new Random();
        for (int i = 0; i < nbtests; i++) {
            TestConfig config = getTestConfig(15, true, false);
            if (config == null) continue;

            Vulnerable p1 = config.p1;
            Vulnerable p2 = config.p2;

            // Tester pour le changement d'équipe lors de la mort
            if (r.nextBoolean()) p2.recevoirDegats(p2.getEnergie() - p2.getMinEnergie() - 0.01, null);
            double vieP1Avant = p1.getEnergie();
            double vieP2Avant = p2.getEnergie();

            Pair<Action, Direction> pair = p1.agir(config.gradient, config.grilleJeu);
            Gradient.TripletMouvement mouvements = config.gradient.getTripletMouvement(config.p1.getPosition());

            // Si direction principale et acceptable ne contient PAS la direction testée, alors on devrait avoir null
            if (mouvements.principale().contains(config.dir) || mouvements.bonne().contains(config.dir)) {
                assertNotNull(pair, "p1.agir() ne devrait pas être null, il y a un adversaire a attaquer dans une direction principale/bonne\n" + formatGrille(config.grilleJeu));
                assertEquals(Action.TypeAction.ATTAQUE, pair.getFirst());
                assertEquals(config.dir, pair.getSecond());

                // On se soigne de la qte de dégats faits
                assertEquals(Math.min(vieP1Avant + p1.getTransferRatio(), p1.getMaxEnergie()), p1.getEnergie(), 0.00001);

                // Si on tombe en dessous de la vie minimale, alors on devrait changer d'équipe
                if (vieP2Avant <= p1.getTransferRatio()) {
                    assertEquals(p2.getMinEnergie(), p2.getEnergie(), 0.00001);
                    assertEquals(p1.getEquipe(), p2.getEquipe());
                } else {
                    assertEquals(vieP2Avant - p1.getTransferRatio(), p2.getEnergie(), 0.00001);
                }
            } else {
                assertNull(pair, "p1.agir() devrait être null, car aucune action est possible\n" + formatGrille(config.grilleJeu));
                assertEquals(vieP1Avant, p1.getEnergie(), 0.00001);
                assertEquals(vieP2Avant, p2.getEnergie(), 0.00001);
            }
        }
    }

}
