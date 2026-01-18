import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Arbeitsteilung:
 * Moustafa Nassli: BeesAlgorithm (Logik, Records, Streams)
 * Valentin Kreuzer: Tests, BeesAlgorithm (Duplikate handeln)
 */
public class Test {

    public static void main(String[] args) {
        System.out.println("Starte Optimierung mit BeesAlgorithm:\n");
        long start = System.currentTimeMillis();

        /**
         * Aufgabe 1: Sinus Funktion, Suche nach Maxima
         * Bereich: [-1800,18000], Maxim bei 90, 450, -270,... (1)
         */
        System.out.println("--- Aufgabe 1: Sinus Maxima ---");
        Function<double[], Double> sinFun = (argsInput) -> Math.sin(Math.toRadians(argsInput[0]));
        double[][] sinBounds = {{-1800,1800}};

        // Compare Funktion - gibt Größen zurück
        BiFunction<Double, Double, Double> maxComp = Math::max;

        long startSinMa = System.currentTimeMillis();
        List<BeesAlgorithm.Stelle> sinResults = BeesAlgorithm.beesAlgorithmus(
                1,
                sinFun,
                sinBounds,
                maxComp,
                30000,
                100,
                30,
                10,
                50,
                20,
                0.05,
                10
        );
        printResults("Sinus Maxima", sinResults, System.currentTimeMillis() - startSinMa);

        /**
         * Aufgabe 2: Rastrigin Funktion, Suche nach Minima
         * Globables Minimum 0 bei (0,0), mehrere lokale Minima
         */
        System.out.println("--- Aufgabe 2: Rastrigin Minima ---");

        Function<double[], Double> rastFun = (val) ->
                10*val.length +
                        (val[0]*val[0] - 10*Math.cos(2*Math.PI*val[0])) +
                        (val[1]*val[1] - 10*Math.cos(2*Math.PI*val[1]));
        double[][] rastBounds = {{-5.12,5.12}, {-5.12,5.12}};
        BiFunction<Double, Double, Double> minComp = Math::min;

        long startRast = System.currentTimeMillis();
        List<BeesAlgorithm.Stelle> rastRes = BeesAlgorithm.beesAlgorithmus(
                2,
                rastFun,
                rastBounds,
                minComp,
                60000,
                150,
                40,
                15,
                60,
                30,
                0.03,
                10
        );
        printResults("Rastrigin", rastRes, System.currentTimeMillis()-startRast);

        /**
         * Aufgabe 3: Himmelblau, Suche nach Minima
         * 4 identische globale Minima bei 0!
         * f(x,y) = (x^2 + y - 11)^2 + (x + y^2 - 7)^2
         */
        System.out.println("--- Aufgabe 3: Himmelblau Minima ---");

        Function<double[], Double> hbFun = (val) -> {
            double x = val[0];
            double y = val[1];
            return Math.pow(x*x + y - 11, 2) + Math.pow(y*y + x -7, 2);
        };
        double[][] hbBounds = {{-6,6},{-6,6}};
        long startHb = System.currentTimeMillis();

        List<BeesAlgorithm.Stelle> hbRes = BeesAlgorithm.beesAlgorithmus(
                2,
                hbFun,
                hbBounds,
                minComp,
                70000,
                150,
                40,
                15,
                60,
                30,
                0.1,
                10
        );
        printResults("Himmelblau", hbRes, System.currentTimeMillis()-startHb);

        long totalTime = System.currentTimeMillis() - start;
        System.out.println("-----------------------");
        System.out.println("Total time: " + totalTime/1000 + "s");
        System.out.println("------------------------");

    }

    // Hilfsmethode für Ausgabe (mit Streams)
    private static void printResults(String label, List<BeesAlgorithm.Stelle> results, long funTime) {
        System.out.println(label + " (" + funTime + "ms): ");
        results.stream()
                .forEach(s ->{
                    String str = Arrays.stream(s.position())
                            .mapToObj(d -> String.format("%8.4f", d))
                            .collect(Collectors.joining(", ", "[", "]"));
                    System.out.printf("\tPos: %s -> Wert: %.8f%n", str, s.value());
                });
    }
}
