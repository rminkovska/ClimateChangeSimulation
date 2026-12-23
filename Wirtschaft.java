import java.util.List;

/**
 *  STYLE: Objektorientiert (Klasse / Nominale Abstraktion)
 *
 *  NOTE: Diese Klasse funktioniert wie eine logische Einheit, sie speichert keinen eigenen Zustand,
 *          sondern sammelt die Berechnungslogik für das Budget (aber die Setting des neuen Budgets ist zu KlimaBudget gegeben)
 *
 *  GOOD: (OO) hoher Klassenzusammenhalt und schwache Kopplung
 *          die Klasse ausschließlich für Berechnung der wirtschaftlichen Aspekte der Simulation verantwortlich.
 *          Schwache Kopplung ist garantiert, weil die Werte nicht aus einer Klasse gelesen sein (es ist unabhängig von anderen Klassen),
 *          sondern polymorph über die Klasse BasisKennzahl iteriert
 *
 */
public class Wirtschaft {

    //ERROR: 'currentClimate' und 'oldBudget' werden nie initialisiert oder verwendet
            //  Ursache: Methoden bekommen diese Werte direkt als Parameters
            // Korrektur: Sollten komplett gelöscht werden.

    private KlimaZustand currentClimate; //ERROR: oldBudget wird nie initializiert oder benutzt, könnte gelöscht werden
    private double oldBudget; //ERROR: oldBudget wird nie initializiert oder benutzt, könnte gelöscht werden

    public Wirtschaft() {}


    /**
     * Berechnet das Budget für das nächste Jahr.
     *
     * PRE: 'currentClimate' kann nicht null sein
     * PRE: 'oldBudget' muss >= 0.0 sein
     * POST: Gibt zurück das neue Budget, das muss >= 0.0 sein
     *
     * @param currentClimate enthält alle aktuellen Messwerte.
     * @param oldBudget das Budget des letzten Jahres.
     * @return das berechnete Budget.
     */
    public double calculateNewBudget(KlimaZustand currentClimate, double oldBudget) {

        List <BasisKennzahl> kennzahlen = currentClimate.getAlleKennzahlen();
        double wohlbefindenWert = 0.0;

        for (BasisKennzahl k : kennzahlen) {
            if ("Wohlbefinden".equals(k.getName())) { // NOTE: Wir finden aktuellen Wohlbefindenwert
                wohlbefindenWert = k.getValue();
                break;
            }
        }

        double newBudget = oldBudget;

        if (wohlbefindenWert > 80.0) { //  NOTE: Das Wohlbefinden ist hoch, +10 %
            newBudget = 1.1 * oldBudget;
        } else if (wohlbefindenWert < 40.0) { // NOTE:  Das Wohlbefinden ist sehr niedrig, -15%
            newBudget = 0.85 * oldBudget ;
        } else if (wohlbefindenWert < 60.0) { // NOTE:  Das Wohlbefinden ist etwas niedrig, -5%
        newBudget = 0.95 * oldBudget ;
        } else {
            newBudget = oldBudget; // NOTE:  Wenn das Wohlbefinden zwischen 60 und 80 liegt, bleibt das Budget gleich
        }

        return newBudget;
    }

    //KORREKTUR, setBudget wird von Wirtschaft zu KlimaBudget gegeben = So kann setBudget und setAvailableBudget private sein = Höher-Data Hiding, niemand außer Budget kann es verändern
}
