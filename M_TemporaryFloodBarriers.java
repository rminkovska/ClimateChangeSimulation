/**
 * STYLE: Objektorientiert (Klasse / Datenkapselung)
 *
 * INV: 'effects' kann nie null sein und muss genau 4 Elemente haben
 * INV: 'cost' muss immer > 0.0 sein
 * HIST: 'buildTime' kann durch Reduzierung nur sinken, bis es 0 erreicht, aber nicht negativ werden
 */

public class M_TemporaryFloodBarriers implements Massnahme{

    private double[] effects = new double[]{0.0, 0.0 , 1.0, 0.0};
    private double cost;
    private int buildTime;
    private int activeTime;
    private static final double IDEAL_WATER = 70.0;
    private static final double MAX_DAILY_CHANGE = 5.0;

    public M_TemporaryFloodBarriers(){
        this.cost = 0.15;
        this.buildTime = 1;
    }

    // POST: Gibt die fixen Kosten von 0.15 zurück (ist > 0.0 von Interface erfüllt)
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
    } //NOTE: Wird nie abgerufen

    // PRE: 'currentClimate' kann nicht null sein und muss die Kennzahl "Wasservorrat" enthalten
    // PRE: interne Array 'effects' muss initialisiert sein und mindestens eine Länge von 2 haben (wegen effects[1])
    // POST: Der Wert an der Position effects[1] wird aktualisiert
    // POST: Der neue Wert von effects[1] ist im Bereich zwischen 0.0 und -MAX_DAILY_CHANGE
    private void updateEffects(KlimaZustand currentClimate) {

        double water = PriorityHelper.getMetricValue(currentClimate, "Wasservorrat");
        effects[1] = 0.0;

        if (water <= IDEAL_WATER) {return;}

        double change = (IDEAL_WATER - water) * 0.1;
        change = Math.max(-MAX_DAILY_CHANGE, change);
        effects[1] = change;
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

        double water = PriorityHelper.getMetricValue( currentClimate, "Wasservorrat" );
        double highRisk = PriorityHelper.calculateHighWasservorratRisk(water);

        return highRisk;
    }

    //POST: Gibt eine völlig neue Instanz von M_TemporaryFloodBarriers zurück (kann nicht null sein)
    @Override
    public Massnahme createNewInstance() {
        return new M_TemporaryFloodBarriers();
    }

}
