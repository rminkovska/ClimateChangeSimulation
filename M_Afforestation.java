/**
 * STYLE: Objektorientiert (Klasse / Datenkapselung)
 *
 * INV: 'effects' kann nie null sein und muss genau 4 Elemente haben
 * INV: 'cost' muss immer > 0.0 sein (hier fix auf 0.3)
 * HIST: 'buildTime' kann durch Reduzierung nur sinken, bis es 0 erreicht, aber nicht negativ werden
 */

public class M_Afforestation implements Massnahme {

    private double[] effects = new double[]{-0.0005, -0.001, 0.999, 0.002};
    private double cost;
    private int buildTime;
    private int activeTime;

    public M_Afforestation() {
        this.cost = 0.3;
    }

    // POST: Gibt die fixen Kosten von 0.3 zurück (ist > 0.0 von Interface erfüllt)
    @Override
    public double getCost() {
        return cost;
    }

    // POST: Gibt die verbleibende Bauzeit zurück (>= 0 von Interface erfüllt)
    @Override
    public int getBuildTime() {
        return buildTime;
    }

    // POST: Die Bauzeit wird fix auf 10 Tage gesetzt (>0 von Interface erfüllt)
    @Override
    public void startBuildTime() {
        this.buildTime = 10;
    }

    // PRE: buildTime muss > 0 sein.
    // POST: buildTime -= 1 genau
    @Override
    public void reduceBuildTime() {
        this.buildTime -= 1;
    }

    //POST: Zurückgegebene Wert muss >= 0 sein oder =-5
    @Override
    public int getActiveTime() {
        return activeTime;
    }

    // PRE: Die Bauzeit muss abgeschlossen sein, bedeutet getBuildTime() == 0
    // POST: Die ActiveTime wird fix auf -5 gesetzt
    public void startActiveTime() {
        this.activeTime = -5;
    }

    // PRE: getActiveTime() muss > 0 sein.
    // POST: ActiveTime -= 1 genau
    @Override
    public void reduceActiveTime() {
        if (this.activeTime > 0) {
            this.activeTime--;
        }
    }

    @Override
    public boolean isActive() {
        return false;
    } //NOTE: Wird nie abgerufen, gibt zurück immer false


    // BAD: (OO) - Verletzung der Datenkapselung (Data-Hiding). (gilt für alle Klasse, die implements Massnahme)
    // Die Methode gibt eine direkte Referenz auf das interne 'effects'-Array zurück, bedeutet ein externer Aufrufer könnte die Werte im Array verändern, was die Invarianten zerstört
    // Besser wäre es, eine Kopie zurückzugeben: return effects.clone(); // KORREKTUR: um Data-Hiding zu verbessern


    public double[] getEffects() {
        return effects;
    }

    // PRE: 'currentClimate' kann nicht null sein
    // POST: Gibt zurück, eine Zahl zwischen 0.0 und 10.0
    @Override
    public double calculatePriority(KlimaZustand currentClimate) {

        // NOTE: Afforestation ist sinnvoll, wenn es viel Co2 in der Luft gibt
        // Bei Afforestation, est ist ein bisschen langsamer Process gegen Co2,
        // aber man kann es vielmal in kleinem Schritten machen, um einen großen Unterschied zu erreichen

        double co2 = PriorityHelper.getMetricValue(currentClimate, "CO2-Konzentration");

        // NOTE: Prüfen, wie hoch Co2-Konzentration ist
        double co2Risk = PriorityHelper.calculateCo2Risk(co2, 0.8, 1.7);

        // NOTE: Die Priorität hängt nur von Co2-Konzetration ab
        // NOTE: Das Ergebnis ist eine Priorität zwischen 0 und 10

        return co2Risk;
    }


    // PRE: 'currentClimate' kann nicht null sein
    // POST: Die Werte im 'currentClimate' werden basierend auf den
    // Effekten dieser Maßnahme aktualisiert
    @Override
    public void impact(KlimaZustand currentClimate) {
        currentClimate.applyEffects(effects);
    }


    //POST: Gibt eine völlig neue Instanz von M_Afforestation zurück (kann nicht null sein)
    @Override
    public Massnahme createNewInstance() {
        return new M_Afforestation();
    }
}
