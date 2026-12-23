import java.util.List;

/**
 * STYLE: Objektorientiert (Klasse / Datenkapselung)
 *
 * INV: 'effects' kann nie null sein und muss genau 4 Elemente haben
 * INV: 'cost' muss immer > 0.0 sein (hier fix auf 0.3)
 * HIST: 'buildTime' kann durch Reduzierung nur sinken, bis es 0 erreicht, aber nicht negativ werden
 */


public class M_CarbonTax implements Massnahme {

    private double[] effects = new double[] {-0.000002, 0.0, 0.9995, -0.0005}; //es ist wirklich effektiv, aber nicht beliebt von Menschen
    private double cost;
    private int buildTime;
    private int activeTime;

    public M_CarbonTax() {
        this.buildTime = 14;
        this.cost = 0.2;
    }

    // POST: Gibt die fixen Kosten von 0.2 zurück (ist > 0.0 von Interface erfüllt)
    @Override
    public double getCost() {
        return cost;
    }

    // POST: Gibt die verbleibende Bauzeit zurück (>= 0 von Interface erfüllt)
    @Override
    public int getBuildTime() {
        return buildTime;
    }

    // POST: Die Bauzeit wird auf 14 Tage gesetzt (>0 von Interface erfüllt)
    @Override
    public void startBuildTime() {
        this.buildTime = 14;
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
    // POST: Die ActiveTime fix auf 45 gesetzt
    public void startActiveTime() {
        this.activeTime = 45;
    } //es ist aktiv für ein halbes Jahr

    // PRE: getActiveTime() muss > 0 sein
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

    // POST: Gibt zurück, den Array mit den Effekten (kann nie null sein)
    public double[] getEffects() {
        return effects;
    } //NOTE: Wird nie abgerufen

    @Override
    // PRE: 'currentClimate' kann nicht null sein
    // POST: Gibt zurück, eine Zahl zwischen 0.0 und 10.0
    public double calculatePriority(KlimaZustand currentClimate) {

        // NOTE: Solaranlagen sind sinnvoll, wenn es wirklich viel Co2 in der Luft gibt
        // NOTE: Bei Akzeptieren neuen Regelungen für Steuer gegen Co2, ist es sehr effektiv und hilft, den CO2-Ausstoß zu reduzieren

        double co2 = PriorityHelper.getMetricValue(currentClimate, "CO2-Konzentration");

        // NOTE: Prüfen, wie hoch Co2-Konzentration ist
        double co2Risk = PriorityHelper.calculateCo2Risk(co2, 1.0, 1.8);

        // NOTE: Die Priorität hängt nur von Co2-Konzetration ab
        // NOTE: Das Ergebnis ist eine Priorität zwischen 0 und 10.

        return co2Risk;

    }

    // PRE: 'currentClimate' kann nicht null sein
    // POST: Die Werte im 'currentClimate' werden basierend auf den Effekten dieser Maßnahme aktualisiert
    @Override
    public void impact(KlimaZustand currentClimate) {
        currentClimate.applyEffects(effects);
    }

    //POST: Gibt eine völlig neue Instanz von M_CarbonTax zurück (kann nicht null sein)
    @Override
    public Massnahme createNewInstance() {
        return new M_CarbonTax();
    }

}
