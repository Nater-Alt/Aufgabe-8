import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class BeesAlgorithm {

    // speichert Position und Ergebnis
    record Stelle(double[] position, Double value) {
    }

    // Suchfeld gespeichert
    record Field(double[] center, double[][] bounds, Double bestValue) {
    }


    // random Position innerhalb der Bounds
    static double[] randomPosition(double[][] bounds) {
        int length = bounds.length;
        double[] pos = new double[length];

        for (int i = 0; i < length; i++) {
            double min = bounds[i][0];
            double max = bounds[i][1];
            pos[i] = Math.random() * (max - min) + min;
        }

        return pos;
    }

    // Berechnet kleinere Grenzen um eine Mitte herum
    static double[][] fieldBounds(double[] center, double[][] originalBounds, double size) {
        int length = center.length;
        double[][] newBounds = new double[length][2];

        for (int i = 0; i < length; i++) {
            double range = originalBounds[i][1] - originalBounds[i][0];
            double half = (range * size) / 2;
            double lower = center[i] - half;
            double upper = center[i] + half;
            newBounds[i][0] = Math.max(originalBounds[i][0], lower);
            newBounds[i][1] = Math.min(originalBounds[i][1], upper);
        }

        return newBounds;
    }

    // action n mal ausgeführt und sammelt Ergebnisse
    static <T> List<T> repeat(int n, Supplier<T> action) {
        return IntStream.range(0, n)
                .mapToObj(i -> action.get())
                .collect(Collectors.toList());
    }

    // beste Stelle aus einer Liste finden
    static Stelle findBest(List<Stelle> stellen, BiFunction<Double, Double, Double> compare) {
        return stellen.stream().reduce((a, b) -> {
            Double better = compare.apply(a.value(), b.value());
            if (better.equals(a.value())) {
                return a;
            } else {
                return b;
            }
        }).orElse(null);
    }

    // Comparator für Sortierung
    static Comparator<Stelle> mComparator(BiFunction<Double, Double, Double> compare) {
        return (a, b) -> {
            Double aVal = a.value();
            Double bVal = b.value();
            if (aVal.equals(bVal)) {
                return 0;
            }

            Double better = compare.apply(aVal, bVal);
            if (better.equals(aVal)) {
                return -1;
            } else {
                return 1;
            }
        };
    }

    // schickt Biene zu random Position
    static BiFunction<Function<double[], Double>, double[][], Stelle> scout = (f, bounds) -> {
        double[] pos = randomPosition(bounds);
        Double value = f.apply(pos);
        return new Stelle(pos, value);
    };

    // durchsucht Feld mit mehreren Bienen
    static Stelle localSearch(Field field, int numBees, Function<double[], Double> f, BiFunction<Double, Double, Double> compare) {
        // sende Bienen im Feld
        List<Stelle> stellen = repeat(numBees, () -> scout.apply(f, field.bounds()));
        Stelle bestInField = findBest(stellen, compare);

        // vergleichen mit until now besten Ergebnis
        Double better = compare.apply(bestInField.value(), field.bestValue());

        if (better.equals(bestInField.value())) {
            return bestInField;
        } else {
            return new Stelle(field.center(), field.bestValue());
        }
    }
    static List<Stelle> filterDuplicates(List<Stelle> stellen, double tolerance) {
        List<Stelle> unique = new ArrayList<>();

        for (Stelle s : stellen) {
            boolean isDuplicate = unique.stream().anyMatch(u -> {
                double dist = 0;
                for (int i = 0; i < s.position().length; i++) {
                    double diff = s.position()[i] - u.position()[i];
                    dist += diff * diff;
                }
                return Math.sqrt(dist) < tolerance;
            });

            if (!isDuplicate) {
                unique.add(s);
            }
        }

        return unique;
    }

    // wandelt Stelle in Suchfeld um
    static Field reportToField(Stelle stelle, double[][] originalBounds, double size) {
        double[][] bounds = fieldBounds(stelle.position(), originalBounds, size);
        return new Field(stelle.position(), bounds, stelle.value());
    }

    // aktualisiert Feld mit neuer Mitte
    static Field updateField(Stelle newBest, double[][] originalBounds, double size) {
        double[][] bounds = fieldBounds(newBest.position(), originalBounds, size);
        return new Field(newBest.position(), bounds, newBest.value());
    }

    // Erkunden dann beste Felder wählen und dann lokal und global weitersuchen
    static List<Stelle> beesAlgorithmus(int numParams, Function<double[], Double> f, double[][] bounds, BiFunction<Double, Double, Double> compare, int steps, int numScouts,
                                        int numBestPatches, int numExcelPatches, int beesPerExcel, int beesPerGood, double patchSize, int numResults) {
        Comparator<Stelle> comp = mComparator(compare);
        List<Stelle> allResults = new ArrayList<>();

        // n Bienen fliegen los
        List<Stelle> stellen = repeat(numScouts, () -> scout.apply(f, bounds));
        allResults.addAll(stellen);
        stellen.sort(comp);

        // beste m Stellen werden zu Feldern
        List<Field> felder = stellen.stream()
                .limit(numBestPatches)
                .map(s -> reportToField(s, bounds, patchSize))
                .collect(Collectors.toList());


        for (int step = 0; step < steps; step++) {
            List<Field> newFields = new ArrayList<>();

            // exzellente Felder Suche mit p Bienen
            for (int i = 0; i < numExcelPatches && i < felder.size(); i++) {
                Field field = felder.get(i);
                Stelle best = localSearch(field, beesPerExcel, f, compare);
                allResults.add(best);
                newFields.add(updateField(best, bounds, patchSize * 0.9));
            }

            // Suche starten mit q Bienen für gute Felder
            for (int i = numExcelPatches; i < numBestPatches && i < felder.size(); i++) {
                Field field = felder.get(i);
                Stelle best = localSearch(field, beesPerGood, f, compare);
                allResults.add(best);
                newFields.add(updateField(best, bounds, patchSize * 0.95));
            }

            // globale Suche mit restlichen Bienen
            List<Stelle> globalStellen = repeat(numScouts - numBestPatches, () -> scout.apply(f, bounds));
            allResults.addAll(globalStellen);

            // kombiniere Ergebnisse
            List<Stelle> currentStellen = Stream.concat(
                    newFields.stream().map(field -> new Stelle(field.center(), field.bestValue())),
                    globalStellen.stream()
            ).collect(Collectors.toList());
            currentStellen.sort(comp);

            // felder für nächste Runde
            felder = currentStellen.stream()
                    .limit(numBestPatches)
                    .map(s -> reportToField(s, bounds, patchSize))
                    .collect(Collectors.toList());
        }

        // beste r Ergebnisse zurückgeben
        List<Stelle> sorted = allResults.stream()
                .sorted(comp)
                .collect(Collectors.toList());

        List<Stelle> unique = filterDuplicates(sorted, 1.0);

        return unique.stream()
                .limit(numResults)
                .collect(Collectors.toList());
    }
}