import java.util.List;

/**
 * STYLE: Procedural (Utility-Klasse)
 *
 * NOTE: Diese Klasse enthält Hilfsmethoden (statische Methoden) zur Berechnung der Risiken
 * und Prioritäten von Maßnahmen anhand der aktuellen Klimawerte.
 */
public class PriorityHelper {

    /**
     * Gibt den aktuellen Wert einer bestimmten Klimakennzahl zurück.
     *
     * BAD: (OO) Schwachstellen wie String-Vergleiche statt Typsicherheit.
     *      Die Names der BasisKennzahlen werden als Strings vergleichen (k.getName().equals(name)).
     *      Besser wäre die Nutzung von Enums oder spezifischen Klassen für die BasisKennzahlen.
     *
     * PRE: 'climate' kann nicht null sein
     * PRE: 'name' kann nicht null oder leer sein
     * POST: Gibt zurück den aktuellen Wert der gesuchten BasisKennzahl
     *
     * @param climate der aktuelle Klimazustand
     * @param name der Name der gesuchten BasisKennzahl
     * @return der aktuelle Wert der BasisKennzahl
     */
    public static double getMetricValue(KlimaZustand climate, String name) {

        List<BasisKennzahl> kennzahlen = climate.getAlleKennzahlen();

        for (BasisKennzahl k : kennzahlen) {
            if (k.getName().equals(name)) {
                return k.getValue();
            }
        }

        throw new IllegalArgumentException ("BasisKennzahl not found: " + name);
    }

    /**
     * Berechnet das Risiko anhand der aktuellen Temperatur.
     *
     * POST: Gibt zurück, ein double zwischen 0.0 und 10.0 als Temperaturrisiko
     *
     * @param temperature die aktuelle Temperatur
     * @return das Temperaturrisiko zwischen 0 und 10
     */
    public static double calculateTemperatureRisk(double temperature) {
        if (temperature <= 25.0) {
            return 0.0;
        }
        if (temperature >= 30.0) {
            return 10.0;
        }
        return (temperature - 25.0) * 2.0;
    }


    /**
     * Berechnet das Risiko anhand der aktuellen CO2-Konzentration.
     *
     * ERROR: Gefahr wegen (maxValue - minValue) = Division durch 0
     * Ursache: (co2 - minValue) / (maxValue - minValue) * 10.0;
     *          minValue = maxValue führt zu einer Division durch 0 = NaN
     * Korrektur: Ein Check 'if (maxValue <= minValue)' am Anfang der Methode würde das verhindern.
     *
     * PRE: 'minValue' muss strikt kleiner sein als 'maxValue' (minValue < maxValue).
     * POST: Gibt zurück, ein double zwischen 0.0 und 10.0 als CO2-Risiko
     *
     * @param co2 die aktuelle CO2-Konzentration
     * @param minValue der minimale Wert ohne Risiko
     * @param maxValue der maximale Wert mit dem höchsten Risiko
     * @return das CO2-Risiko zwischen 0 und 10
     */
    public static double calculateCo2Risk(double co2, double minValue, double maxValue) {

        if (co2 <= minValue) {
            return 0.0;
        }
        if (co2 >= maxValue) {
            return 10.0;
        }
        return (co2 - minValue) / (maxValue - minValue) * 10.0;
    }

    /**
     * Berechnet das Risiko bei einem niedrigen Wasservorrat.
     *
     * POST: Gibt zurück, ein double zwischen 0.0 und 10.0 als Risiko bei Wassermangel
     *
     * @param water der aktuelle Wasservorrat
     * @return das Risiko bei Wassermangel zwischen 0 und 10
     */
    public static double calculateLowWasservorratRisk(double water) {

        if (water >= 40) return 0.0;
        if (water <= 20) return 10.0;

        return (40.0 - water) / 2.0;
    }

    /**
     * Berechnet das Risiko bei einem hohen Wasservorrat.
     *
     * POST: Gibt zurück, ein double zwischen 0.0 und 10.0 als Risiko bei Hochwasser
     *
     * @param water der aktuelle Wasservorrat
     * @return das Risiko bei einem zu hohen Wasservorrat zwischen 0 und 10
     */
    public static double calculateHighWasservorratRisk(double water) {

        if (water <= 80) return 0.0;
        if (water >= 100) return 10.0;

        return (water - 80.0) / 2.0;
    }
}
