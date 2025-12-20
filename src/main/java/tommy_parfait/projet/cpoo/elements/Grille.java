package tommy_parfait.projet.cpoo.elements;

public class Grille {
    private final int size;
    private final Element[][] grille;

    public Grille(int size) {
        this.size = size;
        grille = new Element[size][size];
    }

    public Element getCase(int x, int y) {
        return grille[y][x];
    }




}
