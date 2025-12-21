package tommy_parfait.projet.cpoo.model;

import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.utils.Coordonnees;

public final class Grille {
    private final int size;
    private final Element[][] grille;

    public Grille(int size) {
        this.size = size;
        grille = new Element[size][size];
    }

    public Element getCase(int x, int y) { return grille[y][x]; }

    public Element getCase(Coordonnees c) { return getCase(c.getX(), c.getY()); }

    public void setCase(int x, int y, Element element) {
        grille[y][x] = element;
    }

    public void setCase(Coordonnees c, Element element) {
        setCase(c.getX(), c.getY(), element);
    }

    public int getSize() {
        return size;
    }

    public boolean estMur(int x, int y) {
        Element element = getCase(x, y);
        return element != null && element.estMur();
    }

    public boolean estDedans(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }

    public boolean estDedans(Coordonnees coords) {
        return estDedans(coords.getX(), coords.getY());
    }
}
