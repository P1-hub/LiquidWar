package tommy_parfait.projet.cpoo.gradient;

import tommy_parfait.projet.cpoo.utils.Direction;
import tommy_parfait.projet.cpoo.utils.Pair;

import java.util.ArrayList;
import java.util.List;

public class Gradient {
    private final int size;
    private int[][] board;

    public Gradient(int size) {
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

    public void calculateGradient(int startingX, int startingY) {
        if (!isWithinBounds(startingX, startingY)) throw new IllegalArgumentException("Les coordonnées de départ sont en dehors du tableau!");

        board[startingX][startingY] = 0;

        calculerProchaineEtape(List.of(new Pair<>(startingX, startingY)));
    }

    private void calculerProchaineEtape(List<Pair<Integer, Integer>> aCalculer) {
        ArrayList<Pair<Integer, Integer>> prochaine = new ArrayList<>();

        for (Pair<Integer, Integer> pair : aCalculer) {
            int x = pair.getFirst();
            int y = pair.getSecond();

            for (Direction direction : Direction.values()) {
                int nx = x + direction.dx;
                int ny = y + direction.dy;
                if (!isWithinBounds(nx, ny)) continue;

                if (board[nx][ny] == -1) {
                    prochaine.add(new Pair<>(nx, ny));
                    board[nx][ny] = board[x][y] + 1;
                }
            }
        }

        if (!prochaine.isEmpty()) calculerProchaineEtape(prochaine);
    }

    public int[][] getGradient() {
        return board;
    }
}
