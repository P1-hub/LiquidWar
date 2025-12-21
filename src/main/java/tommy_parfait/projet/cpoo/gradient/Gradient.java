package tommy_parfait.projet.cpoo.gradient;

import tommy_parfait.projet.cpoo.model.Curseur;
import tommy_parfait.projet.cpoo.grille.Grille;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Calcule un Gradient de distance à partir d'une grille et d'un curseur
 */
public final class Gradient {
    private final int size;
    private final int[][] board;
    private final Grille grille;

    /**
     * Création d'un gradiant
     * @param g La grille sur laquelle se baser pour le gradiant
     */
    private Gradient(Grille g) {
        this.grille = g;
        this.size = g.getSize();
        board = new int[size][size];

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                board[i][j] = -1;
            }
        }
    }

    /**
     * Savoir si des coordonnées sont dans les limites du tableau
     * @param x Coordonnée x à tester
     * @param y Coordonnée y à tester
     * @return {@code true} si les coordonnées sont dans le tableau, {@code false} sinon
     */
    public boolean isWithinBounds(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }

    /**
     * Savoir si des coordonnées sont dans les limites du tableau
     * @param coords Les coordonnées
     * @return {@code true} si les coordonnées sont dans le tableau, {@code false} sinon
     */
    public boolean isWithinBounds(Coordonnees coords) {
        return isWithinBounds(coords.getX(), coords.getY());
    }

    /**
     * Calcule un gradiant à partir de coordonnées de départ
     * @param startingX Coordonnée x de départ
     * @param startingY Coordonnée y de départ
     */
    public void calculerGradiant(int startingX, int startingY) {
        if (!isWithinBounds(startingX, startingY)) throw new IllegalArgumentException("Les coordonnées de départ sont en dehors du tableau!");

        board[startingX][startingY] = 0;

        calculerProchaineEtape(List.of(Coordonnees.of(startingX, startingY)), 1);
    }

    /**
     * Calcule un gradiant à partir d'un curseur
     * @param curseur Le curseur à partir duquel calculer le gradiant
     */
    public void calculerGradiant(Curseur curseur) {
        if (!isWithinBounds(curseur.centre())) throw new IllegalArgumentException("Les coordonnées de départ sont en dehors du tableau!");
        int rad = (int) Math.ceil(curseur.radius());
        ArrayList<Coordonnees> startingCoords = new ArrayList<>();

        for (int dx = -rad; dx <= rad; dx++) {
            for (int dy = -rad; dy <= rad; dy++) {
                int nx = curseur.centre().getX() + dx;
                int ny = curseur.centre().getY() + dy;

                if (!isWithinBounds(nx, ny)) continue;
                if (!curseur.estDedans(nx, ny)) continue;

                startingCoords.add(Coordonnees.of(nx, ny));
                board[nx][ny] = 0;
            }
        }

        calculerProchaineEtape(startingCoords, 1);
    }

    /**
     * Calcule la prochaine étape du gradiant
     * @param aCalculer Liste des coordonnées qui ont été affectés à la dernière étape
     * @param n Le numéro de l'étape
     */
    private void calculerProchaineEtape(List<Coordonnees> aCalculer, int n) {
        ArrayList<Coordonnees> prochaine = new ArrayList<>();

        for (Coordonnees pair : aCalculer) {
            int x = pair.getX();
            int y = pair.getY();

            for (Direction direction : Direction.values()) {
                int nx = x + direction.dx;
                int ny = y + direction.dy;
                if (!isWithinBounds(nx, ny)) continue;
                if (board[nx][ny] != -1) continue;

                prochaine.add(Coordonnees.of(nx, ny));
                int value = grille.estMur(nx, ny) ? Integer.MIN_VALUE : n;

                board[nx][ny] = value;

            }
        }

        if (!prochaine.isEmpty()) calculerProchaineEtape(prochaine, n + 1);
    }

    /**
     * Renvoie la valeur du gradiant des coordonnées fournies
     * @param c Les coordonnées
     * @return La valeur du gradiant aux coordonnées fournies
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors du tableau
     */
    public int getValeurGradient(Coordonnees c) {
        return getValeurGradient(c.getX(), c.getY());
    }

    /**
     * Renvoie la valeur du gradiant des coordonnées fournies
     * @param x La valeur en x
     * @param y La valeur en y
     * @return La valeur du gradiant aux coordonnées fournies
     * @throws IllegalArgumentException si les coordonnées fournies sont en dehors du tableau
     */
    public int getValeurGradient(int x, int y) {
        if (!isWithinBounds(x, y)) throw new IllegalArgumentException(String.format("Les coordonnées fournies (%d, %d) sont en dehors de la grille!", x, y));
        return board[x][y];
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int[] line : board) {
            sb.append(Arrays.toString(line));
            sb.append("\n");
        }
        return sb.toString();
    }

    /**
     * Crée et calcule un gradiant à partir d'un curseur donné
     * @param g La grille sur laquelle se baser
     * @param c Le curseur à partir duquel calculer
     * @return Le gradiant associé
     */
    public static Gradient of(Grille g, Curseur c) {
        Gradient gradiant = new Gradient(g);
        gradiant.calculerGradiant(c);
        return gradiant;
    }

    /**
     * Crée et calcule un gradiant à partir de coordonnées de départ
     * @param g La grille sur laquelle se baser
     * @param startingX Coordonnées de départ en x
     * @param startingY Coordonnées de départ en y
     * @return Le gradiant associé
     */
    public static Gradient of(Grille g, int startingX, int startingY) {
        Gradient gradiant = new Gradient(g);
        gradiant.calculerGradiant(startingX, startingY);
        return gradiant;
    }
}
