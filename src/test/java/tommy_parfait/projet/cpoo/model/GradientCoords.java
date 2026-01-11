package tommy_parfait.projet.cpoo.model;

import tommy_parfait.projet.cpoo.elements.Element;
import tommy_parfait.projet.cpoo.elements.Gradient;
import tommy_parfait.projet.cpoo.elements.GrilleJeu;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Calcule un Gradient de distance à partir d'une grille et de coordonnées de départ
 */
public final class GradientCoords implements Gradient {
    private final int size;
    private final int[][] board;
    private final GrilleJeu<Element> grille;

    /**
     * Création d'un gradiant
     * @param g La grille sur laquelle se baser pour le gradiant
     */
    private GradientCoords(GrilleJeu<Element> g) {
        this.grille = g;
        this.size = g.getSize();
        board = new int[size][size];

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                board[i][j] = -1;
            }
        }
    }

    @Override
    public boolean isWithinBounds(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }

    /**
     * Calcule un gradiant à partir de coordonnées de départ
     * @param startingX Coordonnée x de départ
     * @param startingY Coordonnée y de départ
     */
    public void calculerGradiant(int startingX, int startingY) {
        if (!isWithinBounds(startingX, startingY)) throw new IllegalArgumentException("Les coordonnées de départ sont en dehors du tableau!");

        board[startingY][startingX] = 0;

        calculerProchaineEtape(List.of(Coordonnees.of(startingX, startingY)), 1);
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
                if (board[ny][nx] != -1) continue;

                prochaine.add(Coordonnees.of(nx, ny));
                int value = grille.estMur(nx, ny) ? Integer.MIN_VALUE : n;

                board[ny][nx] = value;

            }
        }

        if (!prochaine.isEmpty()) calculerProchaineEtape(prochaine, n + 1);
    }

    @Override
    public int getValeurGradient(int x, int y) {
        if (!isWithinBounds(x, y)) throw new IllegalArgumentException(String.format("Les coordonnées fournies (%d, %d) sont en dehors de la grille!", x, y));
        return board[y][x];
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int[] line : board) {
            sb.append(Arrays.toString(line));
            sb.append("\n");
        }
        return sb.toString();
    }


    /**
     * Crée et calcule un gradiant à partir de coordonnées de départ
     * @param g La grille sur laquelle se baser
     * @param startingX Coordonnées de départ en x
     * @param startingY Coordonnées de départ en y
     * @return Le gradiant associé
     */
    public static Gradient of(GrilleJeu<Element> g, int startingX, int startingY) {
        GradientCoords gradiant = new GradientCoords(g);
        gradiant.calculerGradiant(startingX, startingY);
        return gradiant;
    }
}
