import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * STYLE: Paralleler Teil (Option A - Parallelität)
 *
 * ZIEL: Die Performance des Programms verbessern, indem wir mehrere unabhängige Simulationsläufe gleichzeitig
 *       auf verschiedenen CPU-Kernen berechnen. Der Grund, warum wir das brauchen, liegt in den zufälligen Naturkatastrophen
 *       Weil diese zufällig auftreten, kann ein einzelner Lauf unsere Klimapolitik nicht realistisch repräsentieren
 *       Deshalb möchten wir diese Simulation mehrmals ausführen, um einen realistischen Durchschnittswert zu bekommen
 *
 * WIE MACHEN WIR ES?:
 *       Wir nutzen ExecutorService, Callable und Future.
 *       Das System funktioniert wie eine gut organisierte Restaurantküche:
 *          1. Der ExecutorService ist der "Küchenchef", der die Arbeit automatisch auf die freien Köche (freien CPU-Kerne) verteilt
 *          2. Jede Simulation (Callable) ist eine komplett eigene, unabhängige Bestellung
 *          3. Mit invokeAll() geben wir alle 100 Bestellungen gleichzeitig an die Küche weiter
 *          4. Wir bekommen dafür "Abholbons" (Future-Objekte). Am Ende warten wir einfach blockierend am Tresen,
 *          bis alle 100 Bons fertig gemeldet sind, und fassen dann die Daten zusammen
 *
 * UNTERSTÜTZUNG / BEHINDERUNG DURCH BESTEHENDEN CODE:
 *       Unterstützung (GOOD): Der existierende objektorientierte Code unterstützt diesen Paradigmenwechsel.
 *       Aufgrund der starken Datenkapselung (Encapsulation) in den Klassen KlimaZustand, KlimaBudget und Wirtschaft gibt es keinerlei globalen Zustand.
 *       Jeder Thread generiert durch 'new Simulation()' seine völlig eigenen, isolierten Objekt-Instanzen im Heap-Speicher.
 *       Daher benötigen wir keine fehleranfälligen Synchronisierungs-Mechanismen wie 'synchronized' oder 'ReentrantLock'
 *       und entgehen Deadlocks komplett.
 *
 *       Behinderung (BAD): Der Code in der Simulation-Klasse behindert uns minimal, da die Startwerte (27.0, 30.0, 1.2, 65) hart
 *       in den parameterlosen Konstruktor gecodet sind. Wäre Übergabe eines initialen KlimaZustands im Konstruktor genutzt worden,
 *       könnten wir hier im parallelen Teil viel leichter verschiedene Start-Szenarien gegeneinander antreten lassen.
 */
public class ParallelAnalyse {
    private int numberOfRuns;

    public ParallelAnalyse(int numberOfRuns) {
        this.numberOfRuns = numberOfRuns;
    }

    public void run() {
        // Bekommt die Anzahl der virtuellen CPU-Kerne für Parallelität
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("Starte " + numberOfRuns + " Simulationsläufe parallel auf " + cores + " Kernen.");

        // 1. Der KÜCHENCHEF (Thread-Pool)
        ExecutorService executor = Executors.newFixedThreadPool(cores);
        List<Callable<Simulation>> tasks = new ArrayList<>();

        // 2. Die REZEPTE (Tasks definieren)
        for (int i = 0; i < numberOfRuns; i++) {
            tasks.add(new SimulationTask());
        }

        try {
            long startTime = System.currentTimeMillis();

            // 3. Übergabe der Aufgaben an die Köche(Ausführung) - Liefert sofort Futures zurück
            List<Future<Simulation>> results = executor.invokeAll(tasks);

            // 4. Ergebnisse einsammeln
            aggregateResults(results, startTime);

        } catch (InterruptedException e) {
            System.err.println("Die parallele Ausführung wurde unterbrochen: " + e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            // WICHTIG: Den Thread-Pool immer schließen, sonst beendet sich das Java-Programm nie!
            executor.shutdown();
        }
    }

    private void aggregateResults(List<Future<Simulation>> results, long startTime) {
        double totalOverspend = 0.0;
        int totalKatastrophen = 0;
        int maxKatastrophen = 0;
        int minKatastrophen = Integer.MAX_VALUE;

        double sumEndTemp = 0.0;
        double sumEndCo2 = 0.0;

        for (Future<Simulation> future : results) {
            try {
                // Die BESTELLUNG einlösen (future.get() blockiert, falls der spezifische Thread noch nicht fertig ist)
                Simulation finishedSim = future.get();

                // Katastrophen aggregieren
                int katastrophen = finishedSim.getAnzahlKatastrophen();
                totalKatastrophen += katastrophen;
                if (katastrophen > maxKatastrophen) maxKatastrophen = katastrophen;
                if (katastrophen < minKatastrophen) minKatastrophen = katastrophen;

                // Überschreitungen summieren
                double[] ueberschreitungen = finishedSim.getJahresUeberschreitungen();
                for (double u : ueberschreitungen) {
                    totalOverspend += u;
                }

                // End-Klimawerte auslesen
                KlimaZustand endKlima = finishedSim.getKlimaZustand();
                for (BasisKennzahl k : endKlima.getAlleKennzahlen()) {
                    if (k.getName().equals("Temperatur")) {
                        sumEndTemp += k.getValue();
                    } else if (k.getName().equals("CO2-Konzentration")) {
                        sumEndCo2 += k.getValue();
                    }
                }

            } catch (InterruptedException | ExecutionException e) {
                System.err.println("Fehler beim Abrufen eines Ergebnisses: " + e.getMessage());
            }
        }

        long endTime = System.currentTimeMillis();

        // 5. Konsolenausgabe
        printStatistics(endTime - startTime, totalKatastrophen, minKatastrophen, maxKatastrophen, totalOverspend, sumEndTemp, sumEndCo2);
    }

    private void printStatistics(long durationMs, int totalKatastrophen, int minKat, int maxKat, double totalOverspend, double sumTemp, double sumCo2) {
        System.out.println("\n=== Ergebnisse der parallelen Evaluierung ===");
        System.out.println("Alle " + numberOfRuns + " Simulationen wurden in " + durationMs + " ms berechnet.");
        System.out.println("Gesamte Katastrophen über alle Läufe: " + totalKatastrophen);
        System.out.printf("Katastrophen pro Lauf (Min / Avg / Max): %d / %.2f / %d%n", minKat, (double) totalKatastrophen / numberOfRuns, maxKat);
        System.out.printf("Durchschnittliche Budgetüberschreitung (pro Jahr): %.3f%n", (totalOverspend / (numberOfRuns * 100)));
        System.out.printf("Durchschnittliche Temperatur am Ende (Jahr 100): %.3f%n", sumTemp / numberOfRuns);
        System.out.printf("Durchschnittliche CO2-Konzentration am Ende: %.3f%n", sumCo2 / numberOfRuns);
        System.out.println("=============================================\n");
    }

    /**
     * Innere Klasse für die Kapselung der Aufgabe.
     * Jeder Thread führt die call() Methode aus.
     */
    private static class SimulationTask implements Callable<Simulation> {
        @Override
        public Simulation call() {
            // HIER greift die Objektorientierung: Jeder Thread bekommt seine GANZ EIGENE Simulation.
            Simulation sim = new Simulation();
            sim.simuliere(); // Führt die gesamten 100 Jahre in Isolation aus
            return sim; // Gibt das fertige Simulationsobjekt an das Future zurück
        }
    }
}