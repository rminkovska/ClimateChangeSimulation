/** Aufteilung
 * Wir haben zusammen diskutiert, wie wir die Aufgabe angehen sollten.
 * Wir haben unseren Plan esrellt und mit anderen Kursteilnehmern unsere Ideen besprochen.
 * Wir haben die Aufgaben wie folgt verteilt:
 *
 /**
 * Aufgabenverteilung – Aufgabe 3
 *
 * 1. Rada:
 *    - Bearbeitung der Datei KlimaBudget.java.
 *    - Ergänzung der STYLE-Kommentare zur Kennzeichnung der Programmierparadigmen.
 *    - Überprüfung der Vor- und Nachbedingungen, Invarianten und History-Constraints.
 *    - Analyse der Stärken und Schwächen durch GOOD- und BAD-Kommentare.
 *
 * 2. Borbala:
 *    - Bearbeitung der Klassen für Wirtschaft und Klimaschutzmaßnahmen.
 *    - Ergänzung der STYLE-Kommentare für objektorientierte und prozedurale Teile.
 *    - Überprüfung der Zusicherungen für die objektorientierten Programmteile.
 *    - Analyse des Klassenzusammenhalts und der Objektkopplung.
 *    - Untersuchung der Stärken und Schwächen durch GOOD- und BAD-Kommentare.
 *
 * 3. Alex:
 *    - Bearbeitung der Dateien Simulation.java und Test.java.
 *    - Ergänzung und Überarbeitung der STYLE-Kommentare.
 *    - Untersuchung der Vor- und Nachbedingungen sowie der Invarianten
 *      und History-Constraints.
 *    - Analyse des Kontrollflusses, des dynamischen Bindens und der Datenkapselung.
 *    - Untersuchung der Stärken und Schwächen durch GOOD- und BAD-Kommentare.
 *
 * KI nutzung
 * - Rada: Nutzung von Gemini zur Überprüfung der Rechtschreibung und sprachlichen Verständlichkeit
 * der STYLE:-Kommentare sowie zur Unterstützung beim Verständnis der Zusicherungen.
 * Borbala: Nutzung von Gemini zur Rechtschreibprüfung und Übersetzung von Fachbegriffen und
 * zur sprachlichen Überprüfung der Kommentare.
 * Alex: Nutzung von ChatGPT zur Erklärung der Aufgabenstellung und der Konzepte Vorbedingungen, Nachbedingungen,
 * Invarianten und History-Constraints. Außerdem wurden Formulierungsvorschläge eingeholt und eigene
 * STYLE:-, GOOD:- und BAD:-Kommentare auf fachliche und auch grammatische Richtigkeit überprüft.

 */


/**
 * Diese Klasse beginnt der Simulationen.
 */
/**
 * Invariante: keine
 * History-Constraint: kein History-Constraint notwendig
 */
public class Test { //STYLE: Prozedural - Der Ablauf wird durch Anweisungen, Schleifen und Bedingungen durchgeführt. Die Klasse verfolgt selbst keine Objektzustände.

    // Sucht eine Kennzahl

    /**
     * Vorbedingung: Die Parameter klima und name dürfen nicht null sein.
     * Nachbedingung: Die Methode gibt den Wert der Kennzahl mit dem gesuchten Namen zurück.
     * Die Daten werden nicht verändert.
     */
    // GOOD: Prozedural -Der Kontrollfluss ist einfach und verständlich,
    // und es sind keine globalen Variablen nötig.
    private static double getWert(KlimaZustand klima, String name) { //STYLE: Prozedural -
        // Durchläuft mit einer Schleife die Kennzahlen und sucht nach einem Namen.
        for (BasisKennzahl k : klima.getAlleKennzahlen()) {
            if (k.getName().equals(name)) {
                return k.getValue();
            }
        }
        throw new IllegalArgumentException(name);
    }

    /**
     * Vorbedingung: keine
     * Nachbedingung: die Simulation liefert Ergebnisse für 100 Jahre.
     */

    //BAD: Prozedural - Die verschiedenen Aufgaben - die Tests, die Simulation, die Berechnungen und die Ausgabe könnten auf kleinere Methoden aufgeteilt werden.
    public static void main(String[] args) {  //STYLE: Prozedural und objektorientiert -
        // Tests sind nach einander durchgeführt, aber es gibt auch Methoden, die aufgerufen werden.

        KlimaZustand klima = new KlimaZustand(27.0, 30.0, 1.2, 65.0);
        KlimaBudget budget = new KlimaBudget();

        // Test Gewitter
        double alteTemp = getWert(klima, "Temperatur");
        double altesWasser = getWert(klima, "Wasservorrat");

        Gewitter gewitter = new Gewitter();
        gewitter.impact(klima, budget);

        if (getWert(klima, "Temperatur") < alteTemp &&  getWert(klima, "Wasservorrat") > altesWasser) {
            System.out.println("Gewitter Test erfolgreich");
        } else {
            throw new AssertionError("Gewitter Test fehlgeschlagen");
        }

        // Test Waldbrand
        double altesCo2 = getWert(klima, "CO2-Konzentration");
        budget.subtract(1.0);
        double alteUeberschreitung = budget.getOverspend();

        Waldbrand waldbrand = new Waldbrand();
        waldbrand.impact(klima, budget);

        if (getWert(klima, "CO2-Konzentration") > altesCo2 && budget.getOverspend() > alteUeberschreitung) {
            System.out.println("Waldbrand Test erfolgreich");
        } else {
            throw new AssertionError("Waldbrand Test fehlgeschlagen");
        }

        // Simulation
        Simulation sim = new Simulation();
        sim.simuliere();

        double[] ergebnisse = sim.getJahresUeberschreitungen();

        int jahreMitUeberschreitung = 0;
        double summe = 0.0;

        // Wertet die Jahre aus
        //GOOD: Prozedural - Es werden nur lokale Variablen verwendet.
        // Man kann leichter nachvollziehen, wo sich ihre Werte ändern. Andere Methoden können
        // nicht einfach auf diese lokalen Variablen zugreifen und ihre Werte verändern.
        for (double wert : ergebnisse) { //STYLE: Prozedural - die Schleife verarbeitet// die Überschreitungen aller 100 Jahre
            summe += wert;

            if (wert > 0.0) {
                jahreMitUeberschreitung++;
            }
        }

        System.out.println();
        System.out.println("=== Simulationzusammenfassung ===");// Gibt die Klimawerte aus
        System.out.println();

        for (BasisKennzahl k : sim.getKlimaZustand().getAlleKennzahlen()) {
            System.out.printf("- %s: %.3f%n", k.getName(), k.getValue());
        }
        System.out.println();
        System.out.println("Katastrophen: " + sim.getAnzahlKatastrophen());

        System.out.println("Jahre mit Überschreitung: "
                + jahreMitUeberschreitung);

        System.out.printf("Durchschnittliche Überschreitung: %.3f%n", (double) summe / ergebnisse.length);

        System.out.println();
        System.out.println("=== Ende der Simulationzusammenfassen ===");

        FunktionaleAnalyse.fuehren(sim);

        System.out.println("\n=== PARALLELE EVALUIERUNG STARTET ===");

        // Wir instanziieren die neue Klasse und legen die Anzahl der Simulationen fest
        ParallelAnalyse evaluator = new ParallelAnalyse(100);

        // Parallele Ausführung starten
        evaluator.run();
    }
}
