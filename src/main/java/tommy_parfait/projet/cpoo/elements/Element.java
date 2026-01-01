package tommy_parfait.projet.cpoo.elements;

/**
 * Une interface représentant les éléments de la grille
 */
public interface Element {

    /**
     * Savoir si cet élément est considéré comme un mur
     * @return {@code true} si cet élément doit être considéré comme un mur, {@code false sinon}
     */
    boolean estMur();

    /**
     * Représente un mur
     */
    Element MUR = new Mur();

    class Mur implements Element {
        private Mur() {}

        @Override
        public boolean estMur() {
            return true;
        }
    }
}
