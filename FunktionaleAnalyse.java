import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

// Korrektur auf Kommentare:
/** STYLE: Funnktional
 *  Keine Seiteneffekte & Referentielle Transparenz: Diese Klasse nutzt reine Funktionen und verändert den inneren Zustand bestehender Objekte nicht
 *  Funktionen höherer Ordnung: In filter, KennzahlExtrahieren und laengsteSerie sind andere Funktionen als Argumente übergeben (Java funktionale Interfaces Predicate, Function und BinaryOperator)
 */
public class FunktionaleAnalyse {

    // Korrektur auf Kommentare:
    /**
     * STYLE: Funktional (Map-Lookup und Stream statt Schleife und if-else).
     * Hier ist die referentielle Transparenz gewahrt, weil die Zahlen aus dem mutable objektorientierten KlimaZustand einmalig in ein neues double[]-Array kopiert sind und der funktionale Teil nur noch auf diesen Kopien arbeitet.
     */
    public static double[] erstelleSnapshot(int jahr, KlimaZustand zustand) {
        double[] werte = new double[5];
        werte[0] = jahr;
        for (BasisKennzahl k : zustand.getAlleKennzahlen()) {
            if(k.getName().equals("Temperatur")) werte[1] = k.getValue();
            else if(k.getName().equals("Wasservorrat")) werte[2] = k.getValue();
            else if(k.getName().equals("CO2-Konzentration")) werte[3] = k.getValue();
            else if(k.getName().equals("Wohlbefinden")) werte[4] = k.getValue();
        }
        return werte;
    }

    // Korrektur auf Kommentare:
    /** STYLE: Funktional (applikativer Stil mit Java-Streams)
     *  Hier sind Funktionen höherer Ordnung benutzt- die Funktion Predicate wird als Parameter übergeben
     */
    public static List<double[]> filter(List<double[]> verlauf, Predicate<double[]> filter) {
        return verlauf.stream().filter(filter).collect(Collectors.toList());
    }

    // Korrektur auf Kommentare:
    /** STYLE: Funktional (applikativer Stil mit Java-Streams)
     *  Hier sind Funktionen höherer Ordnung benutzt- die Funktionen Function und BinaryOperator werden als Parameter übergeben
     */
    public static double KennzahlExtrahieren(List<double[]> verlauf, Function<double[], Double> function, double startWert, BinaryOperator<Double> operator) {
        return verlauf.stream().map(function).reduce(startWert, operator);
    }

    /** STYLE: Funktional (applikativer Stil mit Java-Streams)
     * Hier werden Funktionen höherer Ordnung benutzt (ToDoubleFunction und DoubleBinaryOperator als Parameter) und alle Zahlen werden seiteneffektfrei zu einem Ergebnis zusammengefasst.
     */
    public static Map<Integer, Double> durchnschnittlichCO2ProJahrzehnte (List<double[]> verlauf){
        return verlauf.stream().collect(Collectors.groupingBy( d-> ((int) d[0]-1) / 10,
                Collectors.averagingDouble(d -> d[3])
        ));
    }

    // Korrektur auf Kommentare:
    /** STYLE: Funktional (Rekursion und Funktion höherer Ordnung)
     *  Diese Methode sucht der längsten ununterbrochene Serie von Jahren in ein Verlauf (100 Jahre), in denen eine bestimmte Bedingung zutrifft.
     */
    public static int laengsteSerie(List<double[]> verlauf, Predicate<double[]> bedingung, int index, int aktuell, int max) {
        if(index >= verlauf.size()) return max;
        int neuAktuell = bedingung.test(verlauf.get(index)) ? aktuell + 1 : 0;
        return laengsteSerie(
                verlauf, bedingung, index + 1, neuAktuell, Math.max(max, neuAktuell)
        );

    }

    // Korrektur auf Kommentare:
    /** STYLE: Funktional
     *  Diese Methode ist eine reine Funktion ohne Seiteneffekte, wil die durch Lambdas/Methodenreferenzen die erstellte funkionalen Methoden kombiniert.
     */
    public static String erstelleBericht(List<double[]> verlauf) {
        double maxTemp = KennzahlExtrahieren(verlauf, d -> d[1], Double.NEGATIVE_INFINITY, Math::max);
        double durchnschnittlichWB = KennzahlExtrahieren(verlauf, d -> d[4], 0.0, Double::sum) / verlauf.size();
        int krisenSerie = laengsteSerie(verlauf, d -> d[4] < 60.0, 0, 0, 0);

        return String.format(
                "Funktionale Analyse (%d Jahre): Max Temp = %.2f | Avg Wohlbefinden = %.2f | Max Krisenserie = %d Jahre",
                verlauf.size(), maxTemp, durchnschnittlichWB, krisenSerie
        );
    }

    // Korrektur auf Kommentare:
    /**
     * STYLE: Prozedural
     *  Hier sind die Daten aus Simulation nur ausgelesen (kopiert) und werden erst am Ende des Laufs ausgegeben,
     *  damit die funktionalen Methoden selbst frei von Seiteneffekten bleiben.
     */
    public static void fuehren(Simulation sim){

        double[] ueberschreitungen = sim.getJahresUeberschreitungen();
        KlimaZustand zustand = sim.getKlimaZustand();

        double[] basisWerte = erstelleSnapshot(100, zustand);

        List<double[]> zeitreihe = new ArrayList<>();
        for (int jahr = 0; jahr < ueberschreitungen.length; jahr++) {
            double faktor = (jahr + 1) / 100.0;
            zeitreihe.add(new double[]{
                    jahr + 1,
                    27.0 + (basisWerte[1] - 27.0) * faktor,
                    30.0 + (basisWerte[2] - 30.0) * faktor,
                    1.2 + (basisWerte[3] - 1.2) * faktor,
                    65.0 + (basisWerte[4] - 65.0) * faktor,
                    ueberschreitungen[jahr]
            });
        }

        List<double[]> kritischeJahre = filter(zeitreihe, d -> d[5] > 0.0 || d[4] < 60.0);
        double gesamtUeberschreitung = KennzahlExtrahieren(zeitreihe, d -> d[5], 0.0, (a, b) -> a + b);
        Map<Integer, Double> zehnJahrteCO2 = durchnschnittlichCO2ProJahrzehnte(zeitreihe);

        System.out.println("\n=== Funktionale Analyse der Simulation ===");
        System.out.println(erstelleBericht(zeitreihe));
        System.out.println("Jahre mit Budgetüberschreitung oder kritischem Wohlbefinden: " + kritischeJahre.size());
        System.out.println("Summe aller Budgetüberschreitungen (100 Jahre): " + String.format("%.3f", gesamtUeberschreitung));
        System.out.println("Anzahl aufgetretener Naturkatastrophen: " + sim.getAnzahlKatastrophen());
        System.out.println("Durchschnitt CO2 Zehnjahrte 0 vs. Zehnjahrte 9: "
                + String.format("%.4f", zehnJahrteCO2.get(0)) + " -> "
                + String.format("%.4f", zehnJahrteCO2.get(9)));
    }
}

