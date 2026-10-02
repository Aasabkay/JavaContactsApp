package org.example.bench;

import org.example.generator.ContactGenerator;
import org.example.model.Contact;
import org.example.structure.Tree;

import java.util.Random;

public final class TrieBenchmark {

    private static final int[] SIZES = {10_000, 100_000};
    private static final int WARMUP_RUNS = 3;
    private static final int MEASURED_RUNS = 7;
    private static final int PREFIX_QUERIES = 1_000;
    private static final int PREFIX_EXTRA_LETTERS = 2;
    private static final long SEED = 42;

    private static final String[] OPERATIONS = {"Вставка", "Поиск", "Автодополнение", "Подсчёт в поддереве", "Удаление"};

    private static long sink;

    private TrieBenchmark() {
    }

    public static void main(String[] args) {
        double[][] results = new double[OPERATIONS.length][SIZES.length];
        int[] treeSizes = new int[SIZES.length];

        for (int s = 0; s < SIZES.length; s++) {
            Contact[] contacts = generate(SIZES[s]);
            String[] prefixes = prefixes(contacts);
            double[][] runs = new double[OPERATIONS.length][MEASURED_RUNS];

            for (int run = 0; run < WARMUP_RUNS + MEASURED_RUNS; run++) {
                double[] times = measureOnce(contacts, prefixes);
                if (run >= WARMUP_RUNS) {
                    for (int op = 0; op < OPERATIONS.length; op++) {
                        runs[op][run - WARMUP_RUNS] = times[op];
                    }
                }
            }
            for (int op = 0; op < OPERATIONS.length; op++) {
                results[op][s] = median(runs[op]);
            }
            Tree tree = new Tree();
            for (Contact c : contacts) {
                tree.add(c);
            }
            treeSizes[s] = tree.size();
        }

        print(results, treeSizes);
    }

    private static double[] measureOnce(Contact[] contacts, String[] prefixes) {
        Tree tree = new Tree();
        double[] times = new double[OPERATIONS.length];

        long start = System.nanoTime();
        for (Contact c : contacts) {
            tree.add(c);
        }
        times[0] = perOperation(start, contacts.length);

        start = System.nanoTime();
        for (Contact c : contacts) {
            if (tree.findByName(c.getName()) != null) {
                sink++;
            }
        }
        times[1] = perOperation(start, contacts.length);

        start = System.nanoTime();
        for (String prefix : prefixes) {
            sink += tree.autocomplete(prefix).length;
        }
        times[2] = perOperation(start, prefixes.length);

        start = System.nanoTime();
        for (String prefix : prefixes) {
            sink += tree.countByPrefix(prefix);
        }
        times[3] = perOperation(start, prefixes.length);

        start = System.nanoTime();
        for (Contact c : contacts) {
            if (tree.removeByName(c.getName())) {
                sink++;
            }
        }
        times[4] = perOperation(start, contacts.length);

        return times;
    }

    private static Contact[] generate(int count) {
        ContactGenerator generator = new ContactGenerator(new Random(SEED));
        Contact[] contacts = new Contact[count];
        for (int i = 0; i < count; i++) {
            contacts[i] = generator.next();
        }
        return contacts;
    }

    private static String[] prefixes(Contact[] contacts) {
        Random random = new Random(SEED);
        String[] prefixes = new String[PREFIX_QUERIES];
        for (int i = 0; i < PREFIX_QUERIES; i++) {
            String name = contacts[random.nextInt(contacts.length)].getName();
            int length = name.indexOf(' ') + 1 + PREFIX_EXTRA_LETTERS;
            prefixes[i] = name.substring(0, length);
        }
        return prefixes;
    }

    private static double perOperation(long startNanos, int operations) {
        return (System.nanoTime() - startNanos) / 1000.0 / operations;
    }

    private static double median(double[] values) {
        double[] sorted = values.clone();
        for (int i = 1; i < sorted.length; i++) {
            double v = sorted[i];
            int j = i - 1;
            while (j >= 0 && sorted[j] > v) {
                sorted[j + 1] = sorted[j];
                j--;
            }
            sorted[j + 1] = v;
        }
        return sorted[sorted.length / 2];
    }

    private static void print(double[][] results, int[] treeSizes) {
        System.out.printf("%-22s", "Операция, мкс/операция");
        for (int s = 0; s < SIZES.length; s++) {
            System.out.printf(" | N = %-8d", SIZES[s]);
        }
        System.out.println();
        for (int op = 0; op < OPERATIONS.length; op++) {
            System.out.printf("%-22s", OPERATIONS[op]);
            for (int s = 0; s < SIZES.length; s++) {
                System.out.printf(" | %12.3f", results[op][s]);
            }
            System.out.println();
        }
        System.out.printf("%-22s", "Уникальных имён");
        for (int size : treeSizes) {
            System.out.printf(" | %12d", size);
        }
        System.out.println();
        System.out.println("(контрольная сумма: " + sink + ")");
    }
}
