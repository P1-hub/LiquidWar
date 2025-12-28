package tommy_parfait.projet.cpoo.model;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class TestParticule {
    private final Team equipe = new Team("Test", Color.GREEN, Coordonnees.of(0, 0), null);
    private final Team equipe2 = new Team("Test2", Color.RED, Coordonnees.of(0, 0), null);

    private final int nbTests = 100;

    @Test
    public void testDegats() {
        for (int i = 0; i < nbTests; i++) {
            Particule p = new Particule(Coordonnees.of(0, 0), equipe);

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
            Particule p = new Particule(Coordonnees.of(0, 0), equipe);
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
        Particule p = new Particule(Coordonnees.of(0, 0), equipe);
        p.recevoirDegats(100, equipe2);

        assertEquals(equipe2, p.getEquipe());
    }
}
