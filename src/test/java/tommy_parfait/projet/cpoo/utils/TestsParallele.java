package tommy_parfait.projet.cpoo.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Function;

/**
 * Classe contenant diverses méthodes pour exécuter des choses en parallèle
 */
public class TestsParallele {

    private TestsParallele() {}

    /**
     * Crée un certain nombre de threads, attends la fin de leur execution et renvoie leur résultat dans une liste
     * @param count Le nombre de threads à créer
     * @param c Fonction renvoyant le Callable à exécuter selon l'indice i du thread
     * @return Une liste contenant le résultat de tout les threads
     * @param <T> Le type de la fonction
     */
    public static <T> List<T> createAndAwaitResultIndexed(int count, Function<Integer, Callable<T>> c) {
        List<ForkJoinTask<T>> futures = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            futures.add(ForkJoinTask.adapt(c.apply(i)).fork());
        }

        return futures.stream().map(ForkJoinTask::join).toList();
    }

    /**
     * Crée un certain nombre de threads, attends la fin de leur execution et renvoie leur résultat dans une liste
     * @param count Le nombre de threads à créer
     * @param c La fonction à appeler
     * @return Une liste contenant le résultat de tous les threads
     * @param <T> Le type de la fonction
     */
    public static <T> List<T> createAndAwaitResult(int count, Callable<T> c) {
        return createAndAwaitResultIndexed(count, (i) -> c);
    }

    /**
     * Crée un certain nombre de threads exécutant un Runnable et attends la fin de leur execution
     * @param count Le nombre de threads à créer
     * @param r La fonction à appeler
     */
    public static void createAndAwait(int count, Runnable r) {
        List<ForkJoinTask<?>> futures = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            futures.add(ForkJoinTask.adapt(r).fork());
        }

        futures.forEach(ForkJoinTask::join);
    }

}
