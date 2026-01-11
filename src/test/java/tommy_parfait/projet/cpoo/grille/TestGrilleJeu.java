package tommy_parfait.projet.cpoo.grille;

import org.junit.jupiter.api.Test;
import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.GrilleJeu;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static tommy_parfait.projet.cpoo.utils.TestsParallele.createAndAwaitResultIndexed;

/**
 * Tests sur la grille de jeu
 */
public class TestGrilleJeu {
    private final Function<Integer, GrilleJeu<Element>> gridBuilder = GrilleImpl::new;

    /**
     * Place des éléments aléatoires dans une grille de Jeu
     * @param grille La grille dans laquelle placer les éléments
     * @param element L'élément à placer
     * @param qte Le nombre d'élément à placer
     * @param verifieNull Mettre à {@code true} si il faut placer uniquement dans des cases vides
     * @return La liste des coordonnées où l'élément à été placé
     * @param <T> Le type des éléments
     */
    private <T> Set<Coordonnees> placeRandom(GrilleJeu<T> grille, T element, int qte, boolean verifieNull) {
        Random r = new Random();
        Set<Coordonnees> placees = new HashSet<>();
        int size = grille.getSize();
        int loopCount = 0; // Evite de faire une boucle infinie

        for (int i = 0; i < qte; i++) {
            int x = r.nextInt(size);
            int y = r.nextInt(size);


            if (loopCount < 100 && (placees.contains(Coordonnees.of(x, y)) || (!verifieNull || grille.getCase(x, y) == null))) {
                loopCount++;
                i--;
                continue;
            }

            loopCount = 0;
            grille.setCase(x, y, element);
            placees.add(Coordonnees.of(x, y));
        }

        return placees;
    }

    @Test
    public void testSetGet() {
        GrilleJeu<Element> grille = gridBuilder.apply(10);

        Element element1 = () -> false;
        Element element2 = () -> true;

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                grille.setCase(i, j, element1);
                assertEquals(element1, grille.getCase(i, j));
                assertEquals(element1, grille.getCase(Coordonnees.of(i, j)));

                grille.setCase(Coordonnees.of(i, j), element2);
                assertEquals(element2, grille.getCase(i, j));
                assertEquals(element2, grille.getCase(Coordonnees.of(i, j)));
            }
        }
    }

    @Test
    public void testEstDedans() {
        GrilleJeu<Element> grille = gridBuilder.apply(10);

        Random r = new Random();

        for (int i = 0; i < 200; i++) {
            int x = r.nextInt(-10, 20);
            int y = r.nextInt(-10, 20);
            boolean res = grille.estDedans(x, y);

            if (x >= 0 && x < 10 && y >= 0 && y < 10) {
                assertTrue(res);
            } else {
                assertFalse(res);
            }

            assertEquals(res, grille.estDedans(Coordonnees.of(x, y)));
        }
    }

    @Test
    public void testGet() {
        GrilleJeu<Element> grille = gridBuilder.apply(10);

        Random r = new Random();
        Element e = () -> false;

        // Place des éléments au hasard
        Set<Coordonnees> placees = placeRandom(grille, e, 10, false);

        // Le test
        for (int i = 0; i < 200; i++) {
            int x = r.nextInt(-10, 20);
            int y = r.nextInt(-10, 20);

            // Si en dehors de la grille, s'attends à IllegalArgumentException
            if (grille.estDedans(x, y)) {
                // Sinon, si on y a placé quelque chose dedans, on s'assure qu'on a cet élément
                Element res = grille.getCase(x, y);
                if (placees.contains(Coordonnees.of(x, y))) assertEquals(e, res);
                else assertNull(res);

                assertEquals(res, grille.getCase(Coordonnees.of(x, y)));
            } else {
                assertThrows(IllegalArgumentException.class, () -> grille.getCase(x, y));
                assertThrows(IllegalArgumentException.class, () -> grille.getCase(Coordonnees.of(x, y)));
            }
        }
    }

    @Test
    public void testMurs() {
        GrilleJeu<Element> grille = gridBuilder.apply(10);

        Element mur = () -> true;
        Element nonMur = () -> false;

        Set<Coordonnees> placeesMur = placeRandom(grille, mur, 20, true);
        Set<Coordonnees> placeesNonMur = placeRandom(grille, nonMur, 10, false);

        placeesMur.removeAll(placeesNonMur);

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                boolean resMur = grille.estMur(i, j);

                if (placeesMur.contains(Coordonnees.of(i, j))) {
                    assertTrue(resMur);
                } else {
                    assertFalse(resMur);
                }

                assertEquals(resMur, grille.estMur(Coordonnees.of(i, j)));
            }
        }
    }

    @Test
    public void testDeplacementAsync() {
        int nbthreads = 100;
        GrilleJeu<Element> grille = gridBuilder.apply(nbthreads);

        for (int i = 0; i < nbthreads; i++) {
            grille.setCase(0, i, () -> true);
        }

        List<Boolean> deplacements =
                createAndAwaitResultIndexed(nbthreads, (i) -> () -> grille.deplace(0, i, 5, 0, true));

        assertEquals(1, deplacements.stream().filter(r -> r).count());
    }
}
