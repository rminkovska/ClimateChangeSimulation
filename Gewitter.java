import java.util.Random;

public class Gewitter implements Naturkatastrophe{
    private Random random;

    public Gewitter() {
        this.random = new Random();
    }

    @Override
    public boolean trittEin(KlimaZustand klimaZustand) {
        return random.nextDouble() < 0.01;
    }

    @Override
    public void impact(KlimaZustand aktuellesKlima, KlimaBudget budget) {
        // Stärke des Gewitters
        double staerke = 1.0 + random.nextGaussian() * 0.3;
        if (staerke < 0.1) {
            staerke = 0.1;
        }

        // Ändert Temperatur und Wasser
        for (BasisKennzahl k : aktuellesKlima.getAlleKennzahlen()) {

            if (k.getName().equals("Temperatur")) {
                k.setValue(k.getValue() - 0.01*staerke);
            }
            if (k.getName().equals("Wasservorrat")) {
                k.setValue(k.getValue() + 0.2 * staerke);
            }
        }
        budget.subtract(0.005 * staerke); //reduziert Budget
    }

}
