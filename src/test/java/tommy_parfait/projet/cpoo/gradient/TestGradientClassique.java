package tommy_parfait.projet.cpoo.gradient;

import org.junit.jupiter.api.Test;
import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.Gradient;
import tommy_parfait.projet.cpoo.grille.GrilleImpl;
import tommy_parfait.projet.cpoo.elements.GrilleJeu;
import tommy_parfait.projet.cpoo.model.CurseurImpl;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.Random;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestGradientClassique {
    private final Function<Integer, GrilleJeu<Element>> builder = GrilleImpl::new;
    private final Gradient.GradientBuilder gradientBuilder = GradientClassique::of;

    @Test
    public void testClassiqueDistance() {
        GrilleJeu<Element> grille = builder.apply(5);

        Gradient g = GradientClassique.of(grille, 0, 0);

        for (int i = 1; i < 5; i++)  {
            for (int j = 1; j < 5; j++)  {
                assertTrue(g.getValeurGradient(i, j) >= g.getValeurGradient(i - 1, j - 1));
                assertEquals(g.getValeurGradient(i, j), g.getValeurGradient(Coordonnees.of(i, j)));
                assertEquals(Math.abs(i) + Math.abs(j), g.getValeurGradient(i, j));
            }
        }
    }

    @Test
    public void testClassiqueDistanceRandom() {
        Random r = new Random();
        GrilleJeu<Element> grille = builder.apply(1000);

        int startingX = r.nextInt(1000);
        int startingY = r.nextInt(1000);
        Gradient g = GradientClassique.of(grille, startingX, startingY);

        for (int i = 0; i < 1000; i++)  {
            for (int j = 0; j < 1000; j++)  {
                assertEquals(g.getValeurGradient(i, j), g.getValeurGradient(Coordonnees.of(i, j)));
                assertEquals(Math.abs(i - startingX) + Math.abs(j - startingY), g.getValeurGradient(i, j));
            }
        }
    }

    @Test
    public void testClassiqueCurseur() {
        CurseurImpl c = new CurseurImpl(1.5, Coordonnees.of(2, 2));
        GrilleJeu<Element> grille = new GrilleImpl(5);
        Gradient g = GradientClassique.of(grille, c);

        for (int i = 1; i < 5; i++)  {
            for (int j = 1; j < 5; j++)  {
                if (c.estDedans(i, j)) assertEquals(0, g.getValeurGradient(i, j), String.format("Failed on (%d, %d)", i, j));
                else assertTrue(g.getValeurGradient(i, j) != 0, String.format("Failed on (%d, %d)", i, j));
            }
        }
    }

    @Test
    public void testClassiqueCurseurCentre() {
        int[][] grad_curseur = {
                {3, 2, 1, 2, 3},
                {2, 1, 0, 1, 2},
                {1, 0, 0, 0, 1},
                {2, 1, 0, 1, 2},
                {3, 2, 1, 2, 3},
        };

        GrilleJeu<Element> grille = builder.apply(5);
        CurseurImpl c = new CurseurImpl(1, Coordonnees.of(2, 2));
        Gradient g = gradientBuilder.build(grille, c);

        for (int i = 1; i < 5; i++)  {
            for (int j = 1; j < 5; j++)  {
                assertEquals(grad_curseur[i][j], g.getValeurGradient(i, j), String.format("Failed on (%d, %d)", i, j));
            }
        }
    }

    @Test
    public void testClassiqueOffCentre() {
        int[][] grad_curseur = {
                {6, 5, 4, 3, 4},
                {5, 4, 3, 2, 3},
                {4, 3, 2, 1, 2},
                {3, 2, 1, 0, 1},
                {2, 1, 0, 0, 0},
        };

        GrilleJeu<Element> grille = builder.apply(5);
        CurseurImpl c = new CurseurImpl(1, Coordonnees.of(4, 3));
        Gradient g = gradientBuilder.build(grille, c);

        for (int i = 1; i < 5; i++)  {
            for (int j = 1; j < 5; j++)  {
                assertEquals(grad_curseur[i][j], g.getValeurGradient(i, j), String.format("Failed on (%d, %d)", i, j));
            }
        }
    }
}
