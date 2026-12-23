import java.util.Random;

public class Waldbrand implements  Naturkatastrophe{
    private Random random;

    public Waldbrand() {
        this.random = new Random();
    }

    @Override
    public boolean trittEin(KlimaZustand klimaZustand) {
        return random.nextDouble() < 0.003;
    }

    @Override
    public void impact(KlimaZustand aktuellesKlima, KlimaBudget budget) {
        // Stärke des Waldbrandes
        double staerke = 1.0 + random.nextGaussian() * 0.3;

        if (staerke < 0.1) {
            staerke = 0.1;
        }

        // Erhöht CO2
        for (BasisKennzahl k : aktuellesKlima.getAlleKennzahlen()) {

            if (k.getName().equals("CO2-Konzentration")) {
                k.setValue(k.getValue() + 2.0 * staerke);
            }
        }

        // Kosten des Waldbrandes
        budget.subtract(0.01 * staerke);
    }
}
