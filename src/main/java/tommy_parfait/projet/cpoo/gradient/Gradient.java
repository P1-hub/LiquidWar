package tommy_parfait.projet.cpoo.gradient;

import tommy_parfait.projet.cpoo.elements.Curseur;
import tommy_parfait.projet.cpoo.utils.Coordonnees;
import tommy_parfait.projet.cpoo.utils.Direction;

import java.util.ArrayList;
import java.util.List;

public final class Gradient {
    private final int size;
    private final int[][] board;

    private Gradient(int size) {
        this.size = size;
        board = new int[size][size];

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                board[i][j] = -1;
            }
        }
    }

    public boolean isWithinBounds(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }

    public boolean isWithinBounds(Coordonnees coords) {
        return isWithinBounds(coords.getX(), coords.getY());
    }

    public void calculerGradiant(int startingX, int startingY) {
        if (!isWithinBounds(startingX, startingY)) throw new IllegalArgumentException("Les coordonnées de départ sont en dehors du tableau!");

        board[startingX][startingY] = 0;

        calculerProchaineEtape(List.of(Coordonnees.of(startingX, startingY)));
    }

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

        calculerProchaineEtape(startingCoords);
    }

    private void calculerProchaineEtape(List<Coordonnees> aCalculer) {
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
                board[nx][ny] = board[x][y] + 1;

            }
        }

        if (!prochaine.isEmpty()) calculerProchaineEtape(prochaine);
    }

    public int getValeurGradient(Coordonnees c) {
        return board[c.getY()][c.getX()];
    }

    public int getValeurGradient(int x, int y) {
        return board[y][x];
    }

    public static Gradient of(int size, Curseur c) {
        Gradient g = new Gradient(size);
        g.calculerGradiant(c);
        return g;
    }

    public static Gradient of(int size, int startingX, int startingY) {
        Gradient g = new Gradient(size);
        g.calculerGradiant(startingX, startingY);
        return g;
    }
}
