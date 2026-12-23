/**
 * STYLE: Objektorientiert (Interface / Nominale Abstraktion)
 *
 * GOOD: (OO) Schwache Kopplung. Die Simulation interagiert nur polymorph
 *       mit diesem Interface und muss nicht wissen, um welche konkrete Maßnahme es sich handelt.
 *
 * NOTE: Dieses Interface definiert die Methode für alle Massnahmen.
 */

public interface Massnahme {

    /**
     * Gibt die Kosten dieser Maßnahme zurück.
     *
     * POST: Zurückgegebene Wert muss > 0.0 sein.
     *
     * @return die Kosten der Maßnahme als double.
     */
    double getCost();


    /**
     * Gibt die benötigte Bauzeit der Maßnahme in Tagen zurück.
     *
     * POST: Zurückgegebene Wert muss >= 0 sein.
     *
     * @return die Bauzeit der Maßnahme als Tagen.
     */
    int getBuildTime();


    /**
     * Startet den Umsetzungsprozess der Maßnahme.
     *
     * POST: Die interne Variable ist gesetzt, muss >0 sein.
     *
     * Ab diesem Zeitpunkt beginnt die Bauzeit zu laufen, bis die Maßnahme vollständig umgesetzt ist.
     */
    void startBuildTime();


    /**
     * Gibt die verbleibende aktive Dauer der Maßnahme in Tagen zurück.
     *
     * Zurückgegebene Wert muss >= 0 sein oder -5
     *
     * @return die verbleibende aktive Dauer der Maßnahme als Tagen.
     */
    int getActiveTime();


    /**
     * Startet den Ablauf der Maßnahme.
     *
     * PRE: Die Bauzeit muss abgeschlossen sein, bedeutet getBuildTime() == 0.
     * POST: Die interne Variable ist gesetzt
     *
     * Diese gibt an, wie lange die Maßnahme nach ihrer Fertigstellung Auswirkungen auf den Klimazustand hat.
     */
    void startActiveTime();

    //NOTE: getEffects() ist nie aufgerufen, sollte gelöscht werden
    /**
     * Gibt den Array, der enthält die Auswirkung der Maßnahme zurück
     * @return der Array, der enthält die Auswirkung.
     */
    double[] getEffects();


    /**
     * Wendet die Auswirkungen der Maßnahme auf das Klima an.
     *
     * PRE: 'currentClimate' kann nicht null sein
     * POST: Die Werte im 'currentClimate' werden basierend auf den Effekten der Maßnahme aktualisiert
     */
    void impact(KlimaZustand currentClimate);

    /**
     * Berechnet die Priorität der Maßnahme anhand des aktuellen Klimazustands.
     *
     * Die Priorität gibt an, wie dringend die Umsetzung der Maßnahme ist.
     * Höher der zurückgegebene Wert ist, dringender sollte die Maßnahme umgesetzt werden.
     *
     * PRE: 'currentClimate' kann nicht null sein
     * POST: Gibt zurück, eine Zahl zwischen 0.0 und 10.0
     *
     * @param currentClimate der aktuelle Klimazustand,
     *                       anhand dessen die Priorität berechnet wird
     * @return ein double zwischen 0 und 10, der die Priorität der Maßnahme zeigt
     */
    double calculatePriority(KlimaZustand currentClimate);


    /**
     * Verringert die verbleibende Bauzeit der Maßnahme um einen Tag.
     * Diese Methode wird beispielsweise verwendet, um den Fortschritt der Umsetzung im täglichen Simulationsablauf zu berücksichtigen.
     *
     * PRE: getBuildTime() muss > 0 sein.
     * POST: BuildTime -= 1 genau
     *
     */
    void reduceBuildTime();


    /**
     * Verringert die verbleibende aktive Dauer der Maßnahme um einen Tag.
     * Dadurch wird berücksichtigt, wie lange die Maßnahme noch Auswirkungen auf den Klimazustand hat.
     *
     * PRE: getActiveTime() muss > 0 sein.
     * POST: ActiveTime -= 1 genau
     */
    void reduceActiveTime();

    //NOTE: isActive() nie aufgerufen, sollte gelöscht werden
    /**
     * Überprüft, ob die Maßnahme aktuell aktiv ist und somit ihre Auswirkungen auf den Klimazustand entfalten kann.
     *
     * @return true, wenn die Maßnahme aktiv ist, andernfalls false
     */
    boolean isActive();

    /**
     * Erstellt eine neue Instanz dieser Maßnahme.
     *
     * PRE: -
     * POST: Gibt ein neues Maßnahme-Objekt zurück, das nicht null ist
     */
    Massnahme createNewInstance();
}
