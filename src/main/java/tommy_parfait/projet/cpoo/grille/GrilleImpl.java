package tommy_parfait.projet.cpoo.grille;

import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.GrilleJeu;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.Arrays;
import java.util.List;

/**
 * Classe représentant la grille du jeu
 */
public final class GrilleImpl implements GrilleJeu<Element> {
    private final int size;
    private final Element[][] grille;
    private final GridLock lock = new GridLock();

    /**
     * Crée une nouvelle grille d'éléments
     * @param size La taille de la grille
     * @throws IllegalArgumentException si {@code size} est négative ou nulle.
     */
    public GrilleImpl(int size) {
        if (size <= 0) throw new IllegalArgumentException("La taille de la grille doit être strictement positive!");
        this.size = size;
        grille = new Element[size][size];
    }

    @Override
    public Element getCase(int x, int y) {
        if (!estDedans(x, y)) throw new IllegalArgumentException(String.format("Les coordonnées fournies (%d, %d) sont en dehors de la grille!", x, y));
        try {
            lock.readLock(Coordonnees.of(x, y));
            return grille[y][x];
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.readUnlock();
        }
    }

    @Override
    public void setCase(int x, int y, Element element) {
        if (!estDedans(x, y)) throw new IllegalArgumentException(String.format("Les coordonnées fournies (%d, %d) sont en dehors de la grille!", x, y));

        try {
            lock.writeLock(Coordonnees.of(x, y));
            grille[y][x] = element;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.writeUnlock();
        }
    }

    @Override
    public boolean deplace(int x, int y, int nx, int ny, boolean checkNull) {
        if (!estDedans(x, y)) throw new IllegalArgumentException(String.format("Les coordonnées fournies (%d, %d) sont en dehors de la grille!", x, y));
        if (!estDedans(nx, ny)) throw new IllegalArgumentException(String.format("Les nouvelles coordonnées fournies (%d, %d) sont en dehors de la grille!", nx, ny));
        try {
            lock.writeLock(List.of(Coordonnees.of(x, y), Coordonnees.of(nx, ny)));
            if (checkNull && grille[ny][nx] != null) return false;

            grille[ny][nx] = grille[y][x];
            grille[y][x] = null;

            return true;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.writeUnlock();
        }
    }

    @Override
    public int getSize() { return size; }

    @Override
    public boolean estMur(int x, int y) {
        Element element = getCase(x, y);
        return element != null && element.estMur();
    }

    @Override
    public boolean estDedans(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Element[] line : grille) {
            sb.append(Arrays.toString(line));
            sb.append("\n");
        }
        return sb.toString();
    }
}
