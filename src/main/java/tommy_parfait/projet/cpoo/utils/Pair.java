package tommy_parfait.projet.cpoo.utils;

import java.util.Objects;

/**
 * Une classe pour créer des paires d'éléments
 * @param <T> La classe du 1er élément
 * @param <S> La classe du 2nd élément
 */
public class Pair<T, S> {

    private final T fst;
    private final S snd;

    /**
     * Crée une paire de 2 éléments
     * @param fst Le premier élément
     * @param snd Le second élément
     */
    public Pair(T fst, S snd) {
        this.fst = fst;
        this.snd = snd;
    }

    /**
     * Retourne le premier élément de la paire
     * @return Le premier élément de la paire
     */
    public final T getFirst() { return fst; }

    /**
     * Retourne le second élément de la paire
     * @return Le second élément de la paire
     */
    public final S getSecond() { return snd; }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Pair<?, ?> p)) return false;

        return p.fst.equals(fst) && p.snd.equals(snd);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fst, snd);
    }

    /**
     * Savoir si une paire d'éléments est égale à deux éléments
     * @param fst La première composante
     * @param snd La deuxième composante
     * @return {@code true} si les deux éléments sont égaux deux à deux, {@code false} sinon
     */
    public boolean equals(T fst, S snd) {
        return this.fst.equals(fst) && this.snd.equals(snd);
    }

    /**
     * Crée une nouvelle pair à partir de deux éléments
     * @param a La première composante
     * @param b La deuxième composante
     * @return Une pair contenant les deux éléments
     */
    public static <A, B> Pair<A, B> of(A a, B b) {
        return new Pair<>(a, b);
    }

    @Override
    public String toString() {
        return "(" + fst + ", " + snd + ")";
    }

}

