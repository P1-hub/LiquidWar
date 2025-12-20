package tommy_parfait.projet.cpoo.elements;

public interface Element {

    boolean estMur();

    Element MUR = new Mur();
    class Mur implements Element {
        private Mur() {}

        @Override
        public boolean estMur() {
            return true;
        }
    }
}
