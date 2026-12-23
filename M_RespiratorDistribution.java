/**
 * STYLE: Objektorientiert (Klasse / Datenkapselung)
 *
 * INV: 'effects' kann nie null sein und muss genau 4 Elemente haben
 * INV: 'cost' muss immer > 0.0 sein
 * HIST: 'buildTime' kann durch Reduzierung nur sinken, bis es 0 erreicht, aber nicht negativ werden
 */

public class M_RespiratorDistribution implements Massnahme{

    private double[] effects = new double[]{0.0, 0.0 , 1.0, 0.0};
    private double cost;
    private int buildTime;
    private int activeTime;
    private double randomFactor = 0.08 + Math.random() * 0.02;
    private static final double CRITICAL_CO2 = 1.5;

    public M_RespiratorDistribution() {
        this.cost = 0.05;
        this.buildTime = 1;
    }

    // POST: Gibt die fixen Kosten von 0.05 zurück (ist > 0.0 von Interface erfüllt)
    @Override
    public double getCost() {
        return cost;
    }

    // POST: Gibt die verbleibende Bauzeit zurück (>= 0 von Interface erfüllt)
    @Override
    public int getBuildTime() {
        return buildTime;
    }

    // POST: Die Bauzeit wird fix auf 1 Tage gesetzt (>0 von Interface erfüllt)
    @Override
    public void startBuildTime() {
        this.buildTime = 1;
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
    // POST: Die ActiveTime wird auf 10 gesetzt
    public void startActiveTime() {
        this.activeTime = 10;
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

    // PRE: 'currentClimate' kann nicht null sein und muss die Kennzahl "CO2-Konzentration" enthalten
    // PRE: Das interne Array 'effects' muss initialisiert sein und mindestens eine Länge von 4 haben (wegen effects[3])
    // POST: Der Wert an der Position effects[3] wird aktualisiert
    // POST: Der neue Wert von effects[3] ist im Bereich zwischen 0.0 und maximal (0.08 * randomFactor)
    private void updateEffects(KlimaZustand currentClimate) {

        double co2 = PriorityHelper.getMetricValue(currentClimate, "CO2-Konzentration");

        if (co2 < CRITICAL_CO2) {
            effects[3] = 0.0;
            return;
        }

        double wellbeingEffect = Math.min(0.08,(co2 - CRITICAL_CO2 + 1.0) * 0.04);
        effects[3] = wellbeingEffect * randomFactor;
    }

    // PRE: 'currentClimate' kann nicht null sein
    // POST: Die Werte im 'currentClimate' werden basierend auf den
    // Effekten dieser Maßnahme aktualisiert
    @Override
    public void impact(KlimaZustand currentClimate) {
        // Die Wirkung wird an den aktuellen Wasservorrat angepasst.
        updateEffects(currentClimate);
        // Die berechneten Effekte werden angewendet.
        currentClimate.applyEffects(effects);
    }

    // PRE: 'currentClimate' kann nicht null sein
    // POST: Gibt zurück, eine Zahl zwischen 0.0 und 10.0
    @Override
    public double calculatePriority(KlimaZustand currentClimate) {
        double co2 = PriorityHelper.getMetricValue(currentClimate, "CO2-Konzentration");
        if (co2 < CRITICAL_CO2) {
            return 0.0;
        }
        return 10.0;
    }

    //POST: Gibt eine völlig neue Instanz von M_RespiratorDistribution zurück (kann nicht null sein)
    @Override
    public Massnahme createNewInstance() {
        return new M_RespiratorDistribution();
    }


}
