import java.util.List;

/**
 * STYLE: Objektorientiert (Klasse / Datenkapselung)
 *
 * INV: 'effects' kann nie null sein und muss genau 4 Elemente haben
 * INV: 'cost' muss immer > 0.0 sein
 * HIST: 'buildTime' kann durch Reduzierung nur sinken, bis es 0 erreicht, aber nicht negativ werden
 */

public class M_SolarFarm implements Massnahme{

    private double[] effects = new double[] {-0.0002, 0.0, 0.999, 0.0005};
    private double cost;
    private int buildTime;
    private int activeTime;

    public M_SolarFarm() {
        this.cost = 0.45;
        this.buildTime = 30;
    }

    // POST: Gibt die fixen Kosten von 0.45 zurück (ist > 0.0 von Interface erfüllt)
    @Override
    public double getCost() {
        return cost;
    }

    // POST: Gibt die verbleibende Bauzeit zurück (>= 0 von Interface erfüllt)
    @Override
    public int getBuildTime() {
        return buildTime;
    }

    // POST: Die Bauzeit wird fix auf 30 Tage gesetzt (>0 von Interface erfüllt)
    @Override
    public void startBuildTime() {
        this.buildTime = 30;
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
    }//NOTE: Wird nie abgerufen, gibt zurück immer false


    public double[] getEffects() {
        return effects;
    }//NOTE: Wird nie abgerufen

    // PRE: 'currentClimate' kann nicht null sein
    // POST: Gibt zurück, eine Zahl zwischen 0.0 und 10.0
    @Override
    public double calculatePriority(KlimaZustand currentClimate) {

        // Solaranlagen sind sinnvoll, wenn es viel Co2 in der Luft gibt und die Temperatur hoch ist.
        // Bei sonnigem Wetter können Solaranlagen grüne Energie produzieren und so helfen, den Co2-Ausstoß zu reduzieren.

        double temperature = PriorityHelper.getMetricValue(currentClimate, "Temperatur");

        double co2 = PriorityHelper.getMetricValue(currentClimate, "CO2-Konzentration");

        // Prüfen, wie hoch die Temperatur und die Co2-Konzentration sind.
        double temperatureRisk = PriorityHelper.calculateTemperatureRisk(temperature);
        double co2Risk = PriorityHelper.calculateCo2Risk(co2, 0.65, 1.5);

        // Die Priorität hängt von beiden Werten ab, aber co2 spielt eine wichtigere Rolle
        // Das Ergebnis ist eine Priorität zwischen 0 und 10.

        return co2Risk * 0.7 + temperatureRisk * 0.3;

    }

    // PRE: 'currentClimate' kann nicht null sein
    // POST: Die Werte im 'currentClimate' werden basierend auf den
    // Effekten dieser Maßnahme aktualisiert
    @Override
    public void impact(KlimaZustand currentClimate) {
        currentClimate.applyEffects(effects);
    }

    //POST: Gibt eine völlig neue Instanz von M_SolarFarm zurück (kann nicht null sein)
    @Override
    public Massnahme createNewInstance() {
        return new M_SolarFarm();
    }

}
