import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;

public final class ChromosomeIO {
    private ChromosomeIO() {
    }

    public static double[] load(Path path) throws IOException {
        String contents = Files.readString(path).trim();
        if (contents.isEmpty()) {
            throw new IllegalArgumentException("O arquivo do cromossomo está vazio: " + path);
        }

        String[] values = contents.split(",");
        if (values.length != NeuralNetwork.CHROMOSOME_LENGTH) {
            throw new IllegalArgumentException(
                    "Esperados " + NeuralNetwork.CHROMOSOME_LENGTH + " pesos, recebidos " + values.length + ".");
        }

        double[] chromosome = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            try {
                chromosome[i] = Double.parseDouble(values[i].trim());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Peso inválido na posição " + (i + 1) + ".", exception);
            }
            if (!Double.isFinite(chromosome[i])) {
                throw new IllegalArgumentException("O peso na posição " + (i + 1) + " não é finito.");
            }
        }
        return chromosome;
    }

    public static void save(Path path, double[] chromosome) throws IOException {
        if (chromosome == null || chromosome.length != NeuralNetwork.CHROMOSOME_LENGTH) {
            throw new IllegalArgumentException(
                    "O cromossomo deve conter exatamente " + NeuralNetwork.CHROMOSOME_LENGTH + " pesos.");
        }
        for (double gene : chromosome) {
            if (!Double.isFinite(gene)) {
                throw new IllegalArgumentException("Os pesos do cromossomo devem ser números finitos.");
            }
        }
        String contents = DoubleStream.of(chromosome)
                .mapToObj(value -> String.format(Locale.ROOT, "%.17g", value))
                .collect(Collectors.joining(","));
        Files.writeString(path, contents + System.lineSeparator());
    }
}
