public class Chromosome {
    private final double[] genes;
    private double score;

    public Chromosome(double[] genes, double score) {
        if (genes == null || genes.length != NeuralNetwork.CHROMOSOME_LENGTH) {
            throw new IllegalArgumentException(
                    "O cromossomo deve conter exatamente " + NeuralNetwork.CHROMOSOME_LENGTH + " genes.");
        }
        if (!Double.isFinite(score)) {
            throw new IllegalArgumentException("A pontuação deve ser um número finito.");
        }
        for (double gene : genes) {
            if (!Double.isFinite(gene)) {
                throw new IllegalArgumentException("Os genes devem ser números finitos.");
            }
        }
        this.genes = genes.clone();
        this.score = score;
    }

    public double[] getGenes() {
        return genes.clone();
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        if (!Double.isFinite(score)) {
            throw new IllegalArgumentException("A pontuação deve ser um número finito.");
        }
        this.score = score;
    }

}
