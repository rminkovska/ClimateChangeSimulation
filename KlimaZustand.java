import java.util.ArrayList;
import java.util.List;

/**
 * STYLE: Objektorientiert (Klasse / Datenkapselung / Nominale Abstraktion)
 * Diese Klasse funktioniert als "Container" für die BasisKennzahlen des Wetters
 * Hier gibt es Schwache Kopplung: Die Klasse speichert keine konkreten
 * Klassen, sondern eine Liste von Klassen (List<BasisKennzahl>). Dies ermöglicht
 * eine flexible Erweiterung (Hinzufügen neuer Metriken), ohne diese Container-Klasse
 * anpassen zu müssen.
 */

//Invariante: alleKennzahlen != null, enthält keine null-Einträge und umfasst die vier Basiskennzahlen- Temperatur, Wasservorrat, CO2-Konzentration, Wohlbefinden
//History-Constraint: die Referenz auf die Liste alleKennzahlen bleibt nach der Initialisierung im Konstruktor über die gesamte Lebensdauer des Objekts erhalten (sie wird nie wieder null),
//                    die Reihenfolge und Identität der gespeicherten Kennzahl-Objekte bleiben unverändert
public class KlimaZustand {
    private List<BasisKennzahl> alleKennzahlen;

    // Vorbedingung: startTemp, startWasser, startCo2, startWohlbefinden != Double.NaN
    // Nachbedingung: ein neues KlimaZustand-Objekt ist erzeugt, die Liste alleKenzahlen(Inhalt: die vierte Kennzahlen mit den übergebenen Startwerten) ist initialisiert
    public KlimaZustand(double startTemp, double startWasser, double startCo2, double startWohlbefinden) {
        this.alleKennzahlen = new ArrayList<>();

        //NOTE: Hier addieren wir alle Metriken, die Klasse BasisKennzahl haben
        this.alleKennzahlen.add(new BasisKennzahl("Temperatur", startTemp, 0.0002));
        this.alleKennzahlen.add(new BasisKennzahl("Wasservorrat", startWasser, -0.005));
        this.alleKennzahlen.add(new BasisKennzahl("CO2-Konzentration", startCo2, 0.00005));
        this.alleKennzahlen.add(new BasisKennzahl("Wohlbefinden", startWohlbefinden, -0.005));
    }

    /**GOOD(OOP): Deklaration von private List<BasisKennzahl> alleKennzahlen; und updateAll()
     * Kriterium: Datenkapselung und zentralisierte Aktualisierung.
     * Begründung: Die Liste alleKennzahlen ist private und wird über updateAll() einheitlich für alle gespeicherten
     *             BasisKennzahl-Objekte aktualisiert, statt vier separate Aufrufe außerhalb zu verteilen.
     */

    //Vorbedingung: keine
    //Nachbedingung: für jede BasisKennzahl ist updateValue() genau einmal aufgerufen, sodass alle Kennzahlen um einen Schritt aktualisiert wurden
    public void updateAll(){
        for (BasisKennzahl k : alleKennzahlen) {
            k.updateValue();
        }
    }

    /**BAD(OOP): Methode getAlleKennzahlen()
     * Kriterium: Schlechte Datenkapselung
     * Warum gewählt?: Die Methode gibt direkt die interne Referenz 'return this.alleKennzahlen' zurück. Das ist bequem für Klasse
     *                 wie Wirtschaft oder Massnahme, weil sie leicht über die Kennyahlen iterieren können. Es ist aber problematisch, weil
     *                 jeder User von außen die Liste verändern (durch z.B. .clear()) kann.
     * Bessere Lösung: Eine Kopie der Liste zurückzugeben.
     * //KORREKTUR: Um Data-Hiding zu erhöhen haben wir es jetzt verändert, und die vorherige Version auskommentiert
     *
     */
    //Vorbedingung: keine
    //Nachbedingung: gibt die interne Liste zurück, ohne den Zustand der Klassee beim Aufruf zu verändern
    public ArrayList<BasisKennzahl> getAlleKennzahlen() {
        return new ArrayList<>(this.alleKennzahlen);
        //return this.alleKennzahlen; KORREKTUR: Statt Referenz auf der originale, eine Kopie darstellen, und das zurückgeben, so die original kann nicht direkt verändert sein
    }

    //Vorbedingung: massnahme != null
    //Nachbedingung: Die Auswirkungen der übergebenen Maßnahme wurden genau auf this.curentClimate angewendet
    public void impact(Massnahme massnahme) {

        // NOTE: Die passende Wirkung der Maßnahme wird angewendet.
        massnahme.impact(this);
    }
    /**BAD(OOP): Methode applyEffects(double[] effects)
     * Kriterium: Verzicht auf Objektorientierung/ Polymorphie
     * Warum gewählt?: Die Methode greift über "hard- coded" Indizes. Das ist entstanden, weil effects als primitives double[]- Array
     *                 übergeben wurde und es ist schneller zwischen additiven und multiplikativen Effekten zu unterscheiden.
     * Bessere Lösung: Statt double[]- Array eine eigene Klasse(z.B. KlimaEffekt) erstellen. Die speichert: welche Kennzahl betroffen ist,
     *                 die aenderungRate und wie gerechnet wird (Addition oder Multiplikation).
     */

    /**ERROR: Fehlende Längenprüfung:  wenn der User ein effects-Array übergibt, das länger ist als alleKennzahlen.size() oder effects == null ist,
     *        stürzt today.get(i) mit einer IndexOutOfBoundsException (bzw. NullPointerException) ab.
     */

    /**Wendet die Auswirkungen der Maßnahme auf den aktuellen Klimazustand an.
     * Dabei können die verschiedenen Klimakennzahlen entsprechend der jeweiligen Maßnahme verändert werden.
     * @param effects der Array, der enthält die Auswirkung der gegebenen Maßnahme*/

    //Vorbedingung: effect != null && effects.length <= alleKennzahlen.size(); alle Eintrage im Array müssen != Double.NaN sein
    //Nachbedingung: jeder Wert in der Liste alleKennzahlen wurde aktualisiert (effects[2] bei Multiplikation, bei allen anderen effects[i] durch Addition)
    public void applyEffects(double[] effects) {

        List<BasisKennzahl> today = this.getAlleKennzahlen();

        for (int i = 0; i < effects.length; i++) {

            BasisKennzahl todayValue = today.get(i);

            double currentValue = todayValue.getValue();
            double effect = effects[i];

            if (i == 2) {
                // NOTE: CO2: multiplication
                todayValue.setValue(currentValue * effect);
            } else {
                // NOTE: Temperature, water, wellbeing: addition
                todayValue.setValue(currentValue + effect);
            }
        }
    }
}
