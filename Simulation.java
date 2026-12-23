import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Diese Klasse führt die Aufgabe1_Simulation durch.
 * Ein Jahr hat 90 Tage.
 * Die Aufgabe1_Simulation dauert 100 Jahre.
 */
/**
 * Invariante: Das Array jahresUeberschreitungen hat immer 100 Elemente.
 * Die Objekte klimaZustand, budget und wirtschaft bleiben während der Simulation vorhanden.
 * History-Constraint: Der Zähler AnzahlKatastrophen beginnt bei 0 und wird bei jeder Katastrophe um 1 erhöht.
 * Er wird während der Simulation nicht verringert oder zurückgesetzt.
 */
public class Simulation { //STYLE: Objektorientiert - Die Klasse enthält die Daten und Methoden, die für den Ablauf der Simulation benötigt werden. Die Variablen sind private (Datenkapselung)

    private KlimaZustand klimaZustand;
    private KlimaBudget budget;
    private Wirtschaft wirtschaft;
    private List<Naturkatastrophe> katastrophen;
    private int anzahlKatastrophen = 0;
    private double[] jahresUeberschreitungen = new double[100];


    /**
     * Vorbedingung: keine
     * Nachbedingung: Der Klimazustand ist mit den Startwerten 27.0, 30.0, 1.2 und 65.0 initialisiert,
     * Budget und Wirtschaft sind erstellt,
     * die Katastrophenliste enthält Gewitter und Waldbrand,
     * die Jahresüberschreitungen enthält 100 Elemente mit dem Wert 0.0.
     */

    public Simulation() {

        // Startwerte des Klimas
        klimaZustand = new KlimaZustand(27.0, 30.0, 1.2, 65);

        // Erstellt das Budget
        budget = new KlimaBudget();

        // Liste der Katastrophen
        katastrophen = new ArrayList<>();


        katastrophen.add(new Gewitter());
        katastrophen.add(new Waldbrand());

        wirtschaft = new Wirtschaft();
    }

    // Simuliert 100 Jahre
    public void simuliere() {
        //BAD: Prozedural - Der Code wird durch die verschiedenen Bedingungen und Schleifen komplizierter.
        // In diesem langen Block werden Budgetwerte berechnet, gekaufte Maßnahmen gezählt und
        // Ergebnisse ausgegeben.
        for (int jahr = 0; jahr < 100; jahr++) {  //STYLE: Prozedural - Die Simulation wird durch Schleifen und Anweisungen durchgeführt.

            // Neues Budget für das Jahr
            budget.setNewBudget(wirtschaft, klimaZustand);


            for (int tag = 0; tag < 90; tag++) {

                //Tägliche Veränderung des Klimas

                klimaZustand.updateAll();

                // Maßnahmen und Budget berechnen

                budget.calculateDailyBudget(klimaZustand);

                //GOOD: Ojektorientiert - Das Interface macht den Code effizient - funktoniert beide für Waldbrand und Gewitter

                //BAD: Prozedural - Hier haben wir eine Dreifach verschachtelte Schleife. Dadurch wird der Kontrollfluss
                // schwieriger zu verfolgen, besonders wenn später weitere Bedingungen hinzukommen.
                // Prüft alle Katastrophen
                for (Naturkatastrophe k : katastrophen) { //STYLE: Objektorientiert und prozedural- Die Schleife ist prozedural, aber benutzt das Interface Naturkatastrophe für die Klassen Waldbrand und Gewitter - dynamisches Binden.

                    if (k.trittEin(klimaZustand)) {

                        k.impact(klimaZustand, budget);
                        anzahlKatastrophen++;
                    }
                }
            }

            //speichert die Überschreitung
            //GOOD: prozedural - Die Zuordnung zwischen Jahr und Ergebnis ist einfach und nachvollziehbar.
            // Es ist keine zusätzliche Suche oder komplizierte Kontrollstruktur notwendig.
            jahresUeberschreitungen[jahr] = budget.getOverspend();

            /*

            // Statusbericht generieren jedes 10. Jahr
            if (jahr == 0 || (jahr + 1) % 10 == 0) { //STYLE: Prozedural - Es benutzt Bedingung und Schleifen
                double jahresBudget = budget.getBudget();
                double restBudget = budget.getAvailableBudget();
                double ausgaben = jahresBudget - restBudget;

                System.out.printf("--- Jahr %d ---%n", jahr + 1);

                // Wie sieht das Budget aus?
                System.out.printf("Budget: %.3f | Ausgegeben: %.3f | Übrig: %.3f%n",
                        jahresBudget, ausgaben, restBudget);

                System.out.print("Gekaufte Massnahmen in dieser Periode: ");
                List<String> gekaufte = budget.getHistorischeKaeufe();

                if (gekaufte.isEmpty()) {
                    System.out.println("Keine");
                } else {
                    // Wie oft haben wir eine Massnahme in diesen 10 Jahren gekauft?
                    Map<String, Integer> counts = new HashMap<>();
                    for (String s : gekaufte) {
                        counts.put(s, counts.getOrDefault(s, 0) + 1);
                    }

                    List<String> output = new ArrayList<>();
                    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                        output.add(entry.getKey() + " (" + entry.getValue() + "x)");
                    }
                    System.out.println(String.join(", ", output));
                }
                System.out.println();

                // Historie der gekauften Massnahmen für die nächste Periode leeren

             */
            budget.clearHistorischeKaeufe();
        }
    }

    //gibt die Überschreitungen zurück
    //BAD: Die Methode gibt das originale Array zurück, nicht eine Kopie.
    // Andere Klassen können dadurch die gespeicherten Werte verändern.

    public double[] getJahresUeberschreitungen() {
        return jahresUeberschreitungen.clone();
        //return jahresUeberschreitungen; //KORREKTUR: Statt Referenz auf der originale, eine Kopie zurückgeben
    }

    //gibt die Anzahl der Katastrophen zurück
    public int getAnzahlKatastrophen() {
        return anzahlKatastrophen;
    }

    public KlimaZustand getKlimaZustand() {
        return klimaZustand;
    }
}