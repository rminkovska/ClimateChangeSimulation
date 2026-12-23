/**
 * STYLE: Objektorientiert (Klasse / Nominale Abstraktion)
 * Diese Klasse bündelt durch Objektkapselung das Verhalten und Zustände einer einzelner Kennzahl
 * Die internen Attribute (wie name, aktuellerWert, aenderungRate) sind private und werden über Methoden kontrolliert
 */

/**GOOD(OOP): Gesamte Klasse BasisKennzahl
 * Kriterium: Hoher Klassenzusammenhalt
 * Begründung: BasisKennzahl hat genau eine einzige Aufgabe: Sie repräsentiert eine einzelne Klimakennzahl. Alle drei Attribute (name,
 *             aktuellerWert, aenderungRate) und alle Methoden (getValue(), updateValue(), getName(), setValue(), getRate()) arbeiten
 *             direkt und ausschließlich mit diesen Daten zusammen.
 */

// Invariante: name != null und nicht leer, aktuellerWert und aenderungRate sind != Double.NaN
// History-Constraint: name und aenderungRate bleiben unverändert
public class BasisKennzahl {

    private String name;
    private double aktuellerWert;
    private double aenderungRate; //wie schnell ein Kenzahl verändert

    /**ERROR: der User kann name == null übergeben, wird das nicht abgefangen und bei spätere Aufrufe wie
     *        getName().equals(...) wird es abstürzen.
     */

    // Vorbedingung: name != null und nicht leer, aktuellerWert und aenderungRate sind != Double.NaN
    // Nachbedingung: getName(), getValue() sowie getRate() liefern die übergebenen Startwerte für ein neues BasisKennzahl-Objekt
    public BasisKennzahl(String name, double aktuellerWert, double aenderungRate) {
        this.name = name;
        this.aktuellerWert = aktuellerWert;
        this.aenderungRate = aenderungRate;
    }
    // Vorbedingung: keine
    // Nachbedingung: gibt den aktuellen Wert der Kennzahl zurück, ohne den Zustand des Objekts zu verändern
    public double getValue() {
        return this.aktuellerWert;
    }

    // Vorbedingung: keine
    // Nachbedingung: der aktueller Wert der Kennzahl wird in einem Schritt aktuallisiert
    public void updateValue() {
        //NOTE: die Werte verändern sich basierend auf einer definierten Rate
        this.aktuellerWert += this.aenderungRate;
    }

    // Vorbedingung: keine
    // Nachbedingung: gibt den Name der Kennzahl zurück (!= null), ohne den Zustand des Objekts zu verändern
    public String getName() {
        return this.name;
    }

    /**ERROR: setValue(double value) nimmt beliebige Werte, obwohl sie nicht Double.NaN sein dürften
     */
    // Vorbedingung: die Werte müssen nicht Double.NaN sein
    // Nachbedingung: keine
    public void setValue(double value) {
        this.aktuellerWert = value;
    }
    // Vorbedingung: keine
    // Nachbedingung: gibt die unveränderliche Änderungsrate der Kennzahl zurück, ohne den Zustand des Objekts zu verändern
    public double getRate() {return this.aenderungRate;}

}
