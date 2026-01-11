package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import tommy_parfait.projet.cpoo.elements.Vulnerable;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.Random;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static tommy_parfait.projet.cpoo.utils.TestsParallele.createAndAwaitResult;

/**
 * Tests sur les particules seules
 */
public class TestParticule {
    private final Team equipe = new Team("Test", Color.GREEN, Coordonnees.of(0, 0), CurseurImpl::new, null);
    private final Team equipe2 = new Team("Test2", Color.RED, Coordonnees.of(0, 0), CurseurImpl::new, null);

    private final int nbTests = 100;
    private final Vulnerable.VulnerableBuilder builder = Particule::new;

    @Test
    public void testDegats() {
        for (int i = 0; i < nbTests; i++) {
            Vulnerable p = builder.build(Coordonnees.of(0, 0), equipe);

            double startingHealth = p.getEnergie();
            Random r = new Random();
            double damage = r.nextDouble(0.01, 0.9);

            p.recevoirDegats(damage, equipe2);

            assertEquals(startingHealth - damage, p.getEnergie());
            assertEquals(equipe, p.getEquipe());
        }
    }

    @Test
    public void testSoins() {
        for (int i = 0; i < nbTests; i++) {
            Vulnerable p = builder.build(Coordonnees.of(0, 0), equipe);
            p.recevoirDegats(0.5, equipe);

            double startingHealth = p.getEnergie();
            Random r = new Random();
            double soin = r.nextDouble(0.01, 0.49);

            p.recevoirSoin(soin);

            assertEquals(startingHealth + soin, p.getEnergie());
            assertEquals(equipe, p.getEquipe());
        }
    }

    @Test
    public void testChangementEquipe() {
        Vulnerable p = builder.build(Coordonnees.of(0, 0), equipe);
        p.recevoirDegats(100, equipe2);

        assertEquals(equipe2, p.getEquipe());
    }

    @Test
    public void testDegatsMultiThread() {
        double damagePer = 0.5 / nbTests;
        double total = damagePer * nbTests;

        Vulnerable p = builder.build(Coordonnees.of(0, 0), equipe);

        double startingHealth = p.getEnergie();
        Callable<Double> func = () -> {
            Random r = new Random();
            try {
                Thread.sleep(r.nextLong(500));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return p.recevoirDegats(damagePer, null);
        };

        var liste = createAndAwaitResult(nbTests, func);
        liste.forEach(e -> assertEquals(damagePer, e, 0.0000001));

        assertEquals(startingHealth - total, p.getEnergie(), 0.000001);
    }

    @Test
    public void testSoinsMultiThread() {
        double healingPer = 0.5 / nbTests;
        double total = healingPer * nbTests;

        Vulnerable p = builder.build(Coordonnees.of(0, 0), equipe);
        p.recevoirDegats(0.6, null);

        double startingHealth = p.getEnergie();
        Callable<Double> func = () -> {
            Random r = new Random();
            try {
                Thread.sleep(r.nextLong(500));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return p.recevoirSoin(healingPer);
        };

        var liste = createAndAwaitResult(nbTests, func);
        liste.forEach(e -> assertEquals(healingPer, e, 0.0000001));

        assertEquals(startingHealth + total, p.getEnergie(), 0.000001);
    }
}
