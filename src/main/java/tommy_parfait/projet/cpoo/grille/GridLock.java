package tommy_parfait.projet.cpoo.grille;

import tommy_parfait.projet.cpoo.utils.Coordonnees;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;

public final class GridLock  {

    private final HashMap<Thread, List<Coordonnees>> readers = new HashMap<>();
    private final HashMap<Thread, List<Coordonnees>> writers = new HashMap<>();

    private boolean estDisponibleWrite(List<Coordonnees> coords) {
        List<Coordonnees> listRead = readers.values().stream().flatMap(Collection::stream).toList();
        List<Coordonnees> listWrite = writers.values().stream().flatMap(Collection::stream).toList();

        return coords.stream().noneMatch(c -> listRead.contains(c) || listWrite.contains(c));
    }

    private boolean estDisponibleRead(List<Coordonnees> coords) {
        List<Coordonnees> listRead = readers.values().stream().flatMap(Collection::stream).toList();

        return coords.stream().noneMatch(listRead::contains);
    }

    public boolean safeWriteLock(Coordonnees coords, Runnable r) {
        return safeWriteLock(List.of(coords), r);
    }

    public boolean safeWriteLock(List<Coordonnees> coords, Runnable r) {
        try {
            writeLock(coords);
            r.run();
            return true;
        } catch (InterruptedException ignored) {
            return false;
        } finally {
            writeUnlock();
        }
    }

    public boolean safeReadLock(Coordonnees coords, Runnable r) {
        return safeReadLock(List.of(coords), r);
    }

    public boolean safeReadLock(List<Coordonnees> coords, Runnable r) {
        try {
            readLock(coords);
            r.run();
            return true;
        } catch (InterruptedException ignored) {
            return false;
        } finally {
            readUnlock();
        }
    }

    public synchronized void writeLock(Coordonnees coords) throws InterruptedException {
        writeLock(List.of(coords));
    }

    public synchronized void writeLock(List<Coordonnees> coords) throws InterruptedException {
        while (!estDisponibleWrite(coords)) wait();

        writers.put(Thread.currentThread(), List.copyOf(coords));
    }

    public synchronized void writeUnlock() {
        if (writers.remove(Thread.currentThread()) == null) return;
        notify();
    }

    public synchronized void readLock(Coordonnees coords) throws InterruptedException {
        readLock(List.of(coords));
    }

    public synchronized void readLock(List<Coordonnees> coords) throws InterruptedException {
        while (!estDisponibleRead(coords)) wait();
        readers.put(Thread.currentThread(), List.copyOf(coords));
    }

    public synchronized void readUnlock() {
        if (readers.remove(Thread.currentThread()) == null) return;
        notify();
    }
}
