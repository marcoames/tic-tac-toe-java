import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class GeneticAlgorithm {
    private static final int GAMES_PER_DIFFICULTY = 5;
    private static final double MUTATION_STEP = 0.15;

    public static double evaluate(Chromosome chromosome, Random random) {
        if (chromosome == null || random == null) {
            throw new IllegalArgumentException("Cromossomo e gerador aleatório são obrigatórios.");
        }
        Difficulty[] difficulties = Difficulty.values();
        int[] weights = {1, 2, 3};
        double totalScore = 0;
        for (int i = 0; i < difficulties.length; i++) {
            double difficultyScore = 0;
            for (int game = 0; game < GAMES_PER_DIFFICULTY; game++) {
                difficultyScore += new Training(random).playGame(chromosome.getGenes(), difficulties[i]);
            }
            totalScore += weights[i] * difficultyScore / GAMES_PER_DIFFICULTY;
        }
        return totalScore / 6.0;
    }

    public static Chromosome mutate(Chromosome chromosome, double mutationRate, Random random) {
        validateMutationRate(mutationRate);
        if (chromosome == null || random == null) {
            throw new IllegalArgumentException("Cromossomo e gerador aleatório são obrigatórios.");
        }

        double[] genes = chromosome.getGenes();
        for (int i = 0; i < genes.length; i++) {
            if (random.nextDouble() < mutationRate) {
                genes[i] = clamp(genes[i] + random.nextGaussian() * MUTATION_STEP);
            }
        }
        return new Chromosome(genes, 0.0);
    }

    public static Chromosome crossover(Chromosome first, Chromosome second, Random random) {
        if (first == null || second == null || random == null) {
            throw new IllegalArgumentException("Dois pais e um gerador aleatório são obrigatórios.");
        }
        double[] firstGenes = first.getGenes();
        double[] secondGenes = second.getGenes();
        double[] childGenes = new double[firstGenes.length];
        for (int i = 0; i < childGenes.length; i++) {
            childGenes[i] = random.nextBoolean() ? firstGenes[i] : secondGenes[i];
        }
        return new Chromosome(childGenes, 0.0);
    }

    public static Chromosome tournamentSelection(List<Chromosome> population, int tournamentSize, Random random) {
        if (population == null || random == null || population.isEmpty()
                || tournamentSize < 1 || tournamentSize > population.size()) {
            throw new IllegalArgumentException("População, gerador ou tamanho do torneio inválido.");
        }

        int[] candidates = new int[population.size()];
        for (int i = 0; i < candidates.length; i++) {
            candidates[i] = i;
        }
        Chromosome best = null;
        for (int i = 0; i < tournamentSize; i++) {
            int selected = i + random.nextInt(candidates.length - i);
            int candidateIndex = candidates[selected];
            candidates[selected] = candidates[i];
            candidates[i] = candidateIndex;
            Chromosome candidate = population.get(candidateIndex);
            if (best == null || candidate.getScore() > best.getScore()) {
                best = candidate;
            }
        }
        return best;
    }

    public static void geneticAlgorithm(
            int populationSize, int generations, double mutationRate, int tournamentSize) throws IOException {
        geneticAlgorithm(populationSize, generations, mutationRate, tournamentSize, new Random(42));
    }

    public static void geneticAlgorithm(
            int populationSize, int generations, double mutationRate, int tournamentSize, Random random)
            throws IOException {
        if (populationSize < 2 || generations < 1 || tournamentSize < 1 || tournamentSize > populationSize) {
            throw new IllegalArgumentException("Parâmetros da população, gerações ou torneio inválidos.");
        }
        validateMutationRate(mutationRate);
        if (random == null) {
            throw new IllegalArgumentException("O gerador aleatório não pode ser nulo.");
        }

        List<Chromosome> population = new ArrayList<>();
        for (int i = 0; i < populationSize; i++) {
            population.add(new Chromosome(random.doubles(NeuralNetwork.CHROMOSOME_LENGTH, -1, 1).toArray(), 0.0));
        }

        List<Double> bestScores = new ArrayList<>();
        Chromosome globalBest = null;
        double globalBestScore = Double.NEGATIVE_INFINITY;

        for (int generation = 1; generation <= generations; generation++) {
            for (Chromosome chromosome : population) {
                chromosome.setScore(evaluate(chromosome, random));
            }
            population.sort(Comparator.comparingDouble(Chromosome::getScore).reversed());

            Chromosome best = population.get(0);
            bestScores.add(best.getScore());
            if (best.getScore() > globalBestScore) {
                globalBest = new Chromosome(best.getGenes(), best.getScore());
                globalBestScore = best.getScore();
            }

            double averageScore = population.stream().mapToDouble(Chromosome::getScore).average().orElse(0.0);
            System.out.printf(
                    "Geração %d/%d | média: %.2f | melhor: %.2f | recorde: %.2f%n",
                    generation, generations, averageScore, best.getScore(), globalBestScore);

            List<Chromosome> nextGeneration = new ArrayList<>();
            nextGeneration.add(new Chromosome(best.getGenes(), best.getScore()));
            while (nextGeneration.size() < populationSize) {
                Chromosome parent1 = tournamentSelection(population, tournamentSize, random);
                Chromosome parent2 = tournamentSelection(population, tournamentSize, random);
                nextGeneration.add(mutate(crossover(parent1, parent2, random), mutationRate, random));
            }
            population = nextGeneration;
        }

        ChromosomeIO.save(Path.of("best_chromosome.csv"), globalBest.getGenes());
        saveScores(bestScores, Path.of("best_scores.txt"));
        System.out.printf("Melhor pontuação: %.2f. Modelo salvo em best_chromosome.csv.%n", globalBestScore);
    }

    private static void saveScores(List<Double> scores, Path path) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            for (double score : scores) {
                writer.write(Double.toString(score));
                writer.newLine();
            }
        }
    }

    private static void validateMutationRate(double mutationRate) {
        if (!Double.isFinite(mutationRate) || mutationRate < 0 || mutationRate > 1) {
            throw new IllegalArgumentException("A taxa de mutação deve estar entre 0 e 1.");
        }
    }

    private static double clamp(double value) {
        return Math.max(-1.0, Math.min(1.0, value));
    }

    public static void main(String[] args) throws IOException {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 42L;
        int populationSize = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        int generations = args.length > 2 ? Integer.parseInt(args[2]) : 15000;
        geneticAlgorithm(populationSize, generations, 0.1, 2, new Random(seed));
    }
}
