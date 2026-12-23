public interface Naturkatastrophe {

    // Prüft mit resalistischer Wahrscheinlichkeiten, ob das das Ereignis heute eintritt
    boolean trittEin(KlimaZustand klimaZustand);

    // Fügt das impact an Klima und Budget aus
    void impact (KlimaZustand aktuellesKlima, KlimaBudget budget);
}
