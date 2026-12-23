import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;

/**
 *
 * STYLE: Objektorientiert (Klasse / Datenkapselung)
 *      Die Klasse zeigt den Zustand des aktuellen verfügbaren Budgets
 *      Es gibt Datenkapselung wegen den Private variablen.
 *      Die Kopplung ist schwach-, obwohl sie mit der Klasse Wirtschaft eng interagiert,
 *      hat sie volle Kontrolle über Abhebungen und schützt so das Budget vor unkontrollierten Änderungen
 *
 * INV: 'budget' kann nie null oder kleiner als 0.0 sein
 * INV: 'availableBudget' kann nie null sein
 * INV: 'availableMassnahme','activeMassnahme', 'builtMassnahme', 'gekauftMassnahme' kann nie leer sein
 * HIST: 'availableBudget' kann auch kleiner als 0.0 sein durch Käufe
 * HIST: 'gekauftMassnahme' kann nur "wächsen", Elemente können nur hingefügt werden (bis sie wird explizit geleert)
 */
public class KlimaBudget {
    private double availableBudget;
    private double budget;
    private List<Massnahme> availableMassnahme; //KORREKTUR: Zu private gesetzten
    private List<Massnahme> activeMassnahme; //KORREKTUR: Zu private gesetzten
    private List<Massnahme> builtMassnahme; //KORREKTUR: Zu private gesetzten
    private List<String> gekauftMassnahme;



    public KlimaBudget() {
        this.availableBudget = 1.0;
        this.budget = 1.0;
        this.availableMassnahme = new ArrayList<>();
        this.activeMassnahme = new ArrayList<>();
        this.builtMassnahme = new ArrayList<>();
        this.gekauftMassnahme = new ArrayList<>();

        availableMassnahme.add(new M_SolarFarm());
        availableMassnahme.add(new M_Afforestation());
        availableMassnahme.add(new M_CarbonTax());
        availableMassnahme.add(new M_DamConstruction());
        availableMassnahme.add(new M_TemporaryFloodBarriers());
        availableMassnahme.add(new M_EmergencyWaterSupply());
        availableMassnahme.add(new M_CoolingCenters());
        availableMassnahme.add(new M_RespiratorDistribution());
    }

    /**
     * Diese Methode berechnet das tägliche Budget anhand fester Werte.
     *
     * PRE: Eingabe KlimaZustand CurrentClimate kann nicht null sein
     *
     * POST: Wenn eine Passende Massnahme gefunden ist (Entweder haben wir genug Geld,
     * oder wegen der höher Priorität der Massnahme kaufen wir es trotzdem), wird die Massnahme gekauft
     * POST: 'availableBudget' wird mit den Kosten der gewählten Massnahme reduziert
     * POST: 'availableMassnahme', 'activeMassnahme', 'builtMassnahme' werden durch die Methode aktualisiert werden basiert auf ihren eigenen Punkt im Zyklus
     * POST: 'gekauftMassnahme' die gewählte Massnahme wird eingefügt
     */
    public void calculateDailyBudget(KlimaZustand currentClimate) {

        // NOTE: Schritt 1: Überprüfen, wie die Listen heute aussehen.
        List<Massnahme> active = this.activeMassnahme;
        List<Massnahme> built = this.builtMassnahme;
        List<Massnahme> available = this.availableMassnahme;

        Iterator<Massnahme> builtIterator = built.iterator();
        while (builtIterator.hasNext()) {
            Massnahme m = builtIterator.next(); // NOTE: Wir benutzen einen Iterator,
                                                // damit es keine Probleme beim Löschen
                                                // von Elementen gibt.
            if (m.getBuildTime() == 0) { // NOTE: Wenn die BuildTime einer Maßnahme gleich 0 ist,
                builtIterator.remove(); // entfernen wir sie aus der built-Liste, und
                m.startActiveTime(); // NOTE: beginnen wir Ihre aktive Zeit, und
                active.add(m);// deshalb fügen wir sie zur active-Liste hinzu.

            } else {
                m.reduceBuildTime();    // NOTE: Wenn die BuildTime noch nicht 0 ist,
                                        // wird sie um 1 reduziert.
            }
        }

        // NOTE: Schritt 2: Wie ist der aktuelle Klimazustand?

        KlimaZustand todayClimate = currentClimate;

        Iterator<Massnahme> activeIterator = active.iterator(); // NOTE: Wir gehen die Liste mit einem Iterator durch.
        while (activeIterator.hasNext()) {
            Massnahme m = activeIterator.next();
            todayClimate.impact(m); // NOTE: Wir führen die Auswirkungen jeder aktiven Maßnahme aus, und
            m.reduceActiveTime();   // gleichzeitig reduzieren wir die Anzahl der aktive Tage.

            if (m.getActiveTime() == 0) {
                activeIterator.remove();
                available.add(m);
            }
        }

        // NOTE: Schritt 3: Wir möchten die beste Maßnahme finden für unsere heutige Situation.

        if (available.isEmpty()) { // NOTE: Überprüfen, ob es existiert, vor wir es benutzen.
            return;
        }

        Massnahme bestMassnahme = available.getFirst();
        double bestPriority = bestMassnahme.calculatePriority(todayClimate);

        for (Massnahme m : available) { // NOTE: Wir gehen alle Maßnahmen in der available-Liste durch.
                                        // (sie können gebaut werden)
            double currentPriority = m.calculatePriority(todayClimate);
            if (currentPriority > bestPriority) { // NOTE: Wenn eine andere Maßnahme eine höhere
                                                    // und damit bessere Priorität hat,
                                                    // wird sie unsere neue beste Maßnahme.
                bestMassnahme = m;
                bestPriority = currentPriority;
            } else if (currentPriority == bestPriority) { // NOTE: Wenn zwei Maßnahmen die gleiche Priorität haben,
                if (bestMassnahme.getCost() > m.getCost()) { // wählen wir die günstigere Maßnahme.
                    bestMassnahme = m;
                    bestPriority = currentPriority;
                }
            }
        }

        // NOTE: Schritt 4: Überprüfen, ob unser Budget ausreicht.

        double cost = bestMassnahme.getCost();

        if (availableBudget < cost) {   // NOTE: Die beste Maßnahme ist zu teuer.
                                        // Deshalb suchen wir eine andere Maßnahme

            // NOTE: Möglichkeit 1: Die zweitbeste Maßnahme für heute finden.
            Massnahme secondBest = null;
            double secondBestPriority = -1.0;

            for (Massnahme m : available) {
                if (m == bestMassnahme) {
                    continue;
                }
                double currentPriority = m.calculatePriority(todayClimate);
                if (currentPriority > secondBestPriority) {
                    secondBest = m;
                    secondBestPriority = currentPriority;
                }
            }

            if (secondBest != null) {
                if (secondBest.getCost() <= availableBudget && secondBestPriority > 5.0) {

                    // NOTE: Möglichkeit 1:   Die Maßnahme passt ins Budget
                    //                  und hat eine Priorität von mindestens 5.
                    //                  Deshalb KAUFEN wir sie.

                    Massnahme newMassnahme = secondBest.createNewInstance();

                    newMassnahme.startBuildTime();
                    built.add(newMassnahme);
                    this.gekauftMassnahme.add(newMassnahme.getClass().getSimpleName()); // NOTE: Für diese Linie KI war benutzt.
                                                                                        // NOTE: Frage war: Ist es möglich die Name einer Klasse als String zurückgeben?
                    available.remove(newMassnahme);
                    this.subtract(newMassnahme.getCost());

                } else if (secondBest.getCost() > availableBudget && secondBestPriority > 8.0) {

                    // NOTE: Möglichkeit 2:   Die Maßnahme ist zu teuer,
                    //                  aber ihre Priorität ist sehr hoch (über 8).
                    //                  Deshalb KAUFEN wir sie.

                    Massnahme newMassnahme = secondBest.createNewInstance();

                    newMassnahme.startBuildTime();
                    built.add(newMassnahme);
                    this.gekauftMassnahme.add(newMassnahme.getClass().getSimpleName()); // NOTE: Für diese Linie KI war benutzt.
                                                                                        // Frage war: Ist es möglich die Name einer Klasse als String zurückgeben?
                    available.remove(newMassnahme);
                    this.subtract(newMassnahme.getCost());
                }

                // NOTE:  Möglichkeit 3:   Die Maßnahme ist zu teuer
                //                  und ihre Priorität ist nicht hoch genug.
                //                  Deshalb KAUFEN wir sie NICHT.

            }
        } else {

            if (bestPriority >= 1.0) {

                // NOTE:  Die beste Maßnahme passt ins Budget.
                // NOTE:  Deshalb kaufen wir sie.

                Massnahme newMassnahme = bestMassnahme.createNewInstance();

                newMassnahme.startBuildTime();
                built.add(newMassnahme);
                this.gekauftMassnahme.add(newMassnahme.getClass().getSimpleName()); // NOTE: Für diese Linie KI war benutzt.
                                                                                    // NOTE:  Frage war: Ist es möglich die Name einer Klasse als String zurückgeben?
                available.remove(bestMassnahme);
                this.subtract(newMassnahme.getCost());
            }
        }
    }

    /**
     * Gibt zurück, mit wie viel das Budget überschritten wurde.
     * PRE: -
     * POST: Methode muss 0.0 oder eine positive Zahl zurückgeben
     */
    public double getOverspend(){
        if(this.availableBudget < 0.0){
            return Math.abs(this.availableBudget);
        }
        return 0.0;
    }

    /**
     * Zieht die Kosten vom verfügbaren Budget ab
     *
     * PRE: 'costs' muss größer oder gleich 0.0 sein
     * POST: 'availableBudget' ist mit 'costs' reduziert
     */
    public void subtract(double costs) {
        this.availableBudget -= this.budget * costs;
    }

    /**
     * Gibt das aktuelle Budget zurück.
     *
     * PRE: -
     * POST: Gibt zurück den aktuellen Wert von 'budget'
     *
     */
    public double getBudget(){
        return this.budget;
    }

    /**
     * Gibt das aktuell verfügbare Budget zurück.
     *
     * PRE: -
     * POST: Gibt zurück den aktuellen Wert von 'availableBudget'
     *
     */
    public double getAvailableBudget() {
        return this.availableBudget;
    }

    /**
     * Setzt ein neues Budget.
     *
     * PRE: 'budget' kann nicht kleiner oder gleich 0.0 sein
     * POST: internen Variable 'budget' wird mit neuem Wert aktualisiert
     *
     */
    private void setBudget(double budget){
        this.budget = budget;
    }

    /**
     * Setzt das verfügbare Budget.
     *
     * PRE: -
     * POST: internen Variable 'availableBudget' wird mit neuem Wert aktualisiert
     */
    private void setAvailableBudget(double availableBudget) {
        this.availableBudget = availableBudget;
    }

    /**
     * Gibt die Liste der gekauften Maßnahmen zurück.
     *
     * PRE: -
     * POST: Liefert zurück eine Referenz auf interne Liste der gekauften Massnahmen 'gekauftMassnahme'
     *
     */
    public List<String> getHistorischeKaeufe() {
        return new ArrayList<>(this.gekauftMassnahme); //KORREKTUR: Jetzt es macht eine Kopie von der Originale, und gebt die Kopie zurück
        //return this.gekauftMassnahme; KORREKTUR: Im Original diese Methode hat die Referenz direkt auf die Originale zurückgegeben
    }

    /**
     * Leert die Historie der gekauften Maßnahmen.
     *
     * PRE: -
     * POST: interne Liste der gekauftenMassnahmen ist geleert = größe zu 0 gesetzt.
     *
     */
    public void clearHistorischeKaeufe() {
        this.gekauftMassnahme.clear();
    }

    /**
     * Setzt das Budget für das nächste Jahr.
     *
     * @param wirtschaft enthält die Wirtschaft
     * @param currentClimate enthält alle aktuellen Messwerte.
     *
     * PRE: 'currentClimate' kann nicht null sein und muss gültige Kennzahlen enthalten
     * PRE: 'oldBudget' muss >= 0.0 sein.
     * POST: Gibt zurück das neue Budget, das muss >= 0.0 sein (ohne den Zustand des Systems zu verändern)
     */
    public void setNewBudget(Wirtschaft wirtschaft, KlimaZustand currentClimate ) {
        double newBudget = wirtschaft.calculateNewBudget(currentClimate, this.budget);
        this.setAvailableBudget(newBudget);
        this.setBudget(newBudget);
    }
    //KORREKTUR: Von Wirtschaft genommen, so setBudget und setAbailableBudget können private sein, und niemand außer Budget kann es verändern
    //           Aber Wirtschaft hält seine Rolle als eine Rechnen-Einheit für Bestimmen wie das Budget sich verändert
}
