package tommy_parfait.projet.cpoo.grille;

import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Une classe permettant de créer un verrou selon les coordonnées
 * Autorise plusieurs lectures simultanées
 */
public final class GridLock {

    private final HashMap<Thread, List<Coordonnees>> readers = new HashMap<>();
    private final HashMap<Thread, List<Coordonnees>> writers = new HashMap<>();

    /**
     * Savoir si on peut écrire sur <b>toutes</b> les coordonnées données en argument
     * @param coords Liste de coordonnées à vérifier
     * @return {@code true} si on peut écrire aux coordonnées actuelles, {@code false} sinon
     */
    private boolean estDisponibleWrite(List<Coordonnees> coords) {
        // Si ce n'est déjà pas disponible en lecture, alors ce ne sera pas disponible en écriture
        if (!estDisponibleRead(coords)) return false;

        // Sinon, on vérifie que personne n'est déjà en train de lire les coordonnés passés
        Set<Coordonnees> listRead = readers.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());
        return coords.stream().noneMatch(listRead::contains);
    }

    /**
     * Savoir si on peut lire sur <b>toutes</b> les coordonnées données en argument
     * @param coords Liste de coordonnées à vérifier
     * @return {@code true} si on peut lire aux coordonnées actuelles, {@code false} sinon
     */
    private boolean estDisponibleRead(List<Coordonnees> coords) {
        // On vérifie que personne n'est en train de mettre à jour les coordonnées qu'on essaye de lire
        Set<Coordonnees> listRead = writers.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());

        return coords.stream().noneMatch(listRead::contains);
    }

    /**
     * Bloque en écriture les coordonnées passées en argument
     * @param coords Coordonnées à bloquer en écriture
     * @throws InterruptedException Si le thread est interrompu
     */
    public synchronized void writeLock(Coordonnees coords) throws InterruptedException {
        writeLock(List.of(coords));
    }

    /**
     * Bloque en écriture une liste de coordonnées passées en argument
     * @param coords Liste de coordonnées à bloquer en écriture
     * @throws InterruptedException Si le thread est interrompu
     */
    public synchronized void writeLock(List<Coordonnees> coords) throws InterruptedException {
        while (!estDisponibleWrite(coords)) wait();

        writers.put(Thread.currentThread(), List.copyOf(coords));
    }

    /**
     * Libère les coordonnés bloqués en écriture par le thread actuel
     */
    public synchronized void writeUnlock() {
        if (writers.remove(Thread.currentThread()) == null) return;
        notify();
    }

    /**
     * Bloque en lecture les coordonnées passées en argument
     * @param coords Coordonnées à bloquer en lecture
     * @throws InterruptedException Si le thread est interrompu avant d'avoir pu prendre les ressources
     */
    public synchronized void readLock(Coordonnees coords) throws InterruptedException {
        readLock(List.of(coords));
    }

    /**
     * Bloque en lecture une liste de coordonnées passées en argument
     * @param coords Liste de coordonnées à bloquer en lecture
     * @throws InterruptedException Si le thread est interrompu avant d'avoir pu prendre les ressources
     */
    public synchronized void readLock(List<Coordonnees> coords) throws InterruptedException {
        while (!estDisponibleRead(coords)) wait();
        readers.put(Thread.currentThread(), List.copyOf(coords));
    }

    /**
     * Libère les coordonnés bloqués en lecture par le thread actuel
     */
    public synchronized void readUnlock() {
        if (readers.remove(Thread.currentThread()) == null) return;
        notify();
    }
}
