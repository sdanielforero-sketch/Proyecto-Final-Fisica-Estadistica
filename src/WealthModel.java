import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class WealthModel {
    public enum EnsembleMode {
        MICROCANONICAL("Microcanónico M(N, M) — Sistema Aislado"),
        CANONICAL("Canónico C(n, T_e) — Sub-sistema en Baño Térmico"),
        EQUIVALENCE("Equivalencia M(N, M) ≡ C(n, T_e) — Comparación");

        private final String label;
        EnsembleMode(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum Regime {
        DRAGULESCU_YAKOVENKO("Boltzmann-Gibbs (λ = 0)"),
        CHAKRABORTI_CHAKRABARTI("Ahorro Uniforme (λ > 0, Gamma)"),
        HETEROGENEOUS_PARETO("Ahorro Heterogéneo (λ_i, Pareto)");

        private final String label;
        Regime(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum InitialCondition {
        UNIFORM("Uniforme: m_i = 1.0 (S(0) = 0)"),
        RANDOM_UNIFORM("Aleatoria: m_i ~ U(0, 2)"),
        CONCENTRATED_ELITE("Élite 1%: 1% posee el 100%");

        private final String label;
        InitialCondition(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private int numAgents;
    private double[] wealth;
    private double[] savingPropensity;
    private double initialTotalWealth;

    private EnsembleMode ensembleMode = EnsembleMode.MICROCANONICAL;
    private Regime regime = Regime.DRAGULESCU_YAKOVENKO;
    private InitialCondition initialCondition = InitialCondition.UNIFORM;
    private double uniformLambda = 0.40;
    private long mcsCount = 0;

    public static final int NUM_BINS = 60;
    public static final double MAX_WEALTH_BIN = 6.0;
    private final double[] empiricalPdfGlobal = new double[NUM_BINS];
    private final double[] empiricalPdfCanonical = new double[NUM_BINS];
    private final double[] theoreticalPdf = new double[NUM_BINS];

    private static final int MAX_HISTORY = 450;
    private final List<Double> entropyHistory = new ArrayList<>();
    private final List<Double> giniHistory = new ArrayList<>();

    private int subEnsembleSize = 150;
    private double lastSubWealth = 150.0;
    private long subSamples = 0;
    private double subMean = 0.0;
    private double subM2 = 0.0;

    public WealthModel(int numAgents) {
        this.numAgents = numAgents;
        allocateArrays();
        reset();
    }

    private void allocateArrays() {
        this.wealth = new double[numAgents];
        this.savingPropensity = new double[numAgents];
        this.initialTotalWealth = numAgents * 1.0;
    }

    public void setNumAgents(int newNumAgents) {
        if (newNumAgents < 400) newNumAgents = 400;
        this.numAgents = newNumAgents;
        if (this.subEnsembleSize >= newNumAgents / 2) {
            this.subEnsembleSize = Math.max(20, newNumAgents / 10);
        }
        allocateArrays();
        reset();
    }

    public void setSubEnsembleSize(int newSubSize) {
        this.subEnsembleSize = Math.min(Math.max(20, newSubSize), Math.max(20, numAgents / 2));
        resetSubEnsembleStats();
        updateObservables();
    }

    public void setInitialCondition(InitialCondition ic) {
        this.initialCondition = ic;
        reset();
    }

    public void reset() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i < numAgents; i++) {
            savingPropensity[i] = rng.nextDouble(0.0, 0.99);
        }

        if (initialCondition == InitialCondition.UNIFORM) {
            Arrays.fill(wealth, 1.0);
        } else if (initialCondition == InitialCondition.RANDOM_UNIFORM) {
            double sum = 0.0;
            for (int i = 0; i < numAgents; i++) {
                wealth[i] = rng.nextDouble(0.0, 2.0);
                sum += wealth[i];
            }
            double scale = initialTotalWealth / sum;
            for (int i = 0; i < numAgents; i++) wealth[i] *= scale;
        } else {
            Arrays.fill(wealth, 0.0);
            int eliteCount = Math.max(1, numAgents / 100);
            double share = initialTotalWealth / eliteCount;
            for (int i = 0; i < eliteCount; i++) {
                wealth[i] = share;
            }
        }

        mcsCount = 0;
        entropyHistory.clear();
        giniHistory.clear();
        resetSubEnsembleStats();
        updateObservables();
    }

    public void resetSubEnsembleStats() {
        subSamples = 0;
        subMean = 0.0;
        subM2 = 0.0;
    }

    public void stepMCS() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int step = 0; step < numAgents; step++) {
            int i = rng.nextInt(numAgents);
            int j = rng.nextInt(numAgents);
            if (i == j) continue;

            double eps = rng.nextDouble();
            double wi = wealth[i];
            double wj = wealth[j];

            if (regime == Regime.DRAGULESCU_YAKOVENKO) {
                double sum = wi + wj;
                wealth[i] = eps * sum;
                wealth[j] = (1.0 - eps) * sum;
            } else if (regime == Regime.CHAKRABORTI_CHAKRABARTI) {
                double pool = (1.0 - uniformLambda) * (wi + wj);
                wealth[i] = uniformLambda * wi + eps * pool;
                wealth[j] = uniformLambda * wj + (1.0 - eps) * pool;
            } else {
                double li = savingPropensity[i];
                double lj = savingPropensity[j];
                double pool = (1.0 - li) * wi + (1.0 - lj) * wj;
                wealth[i] = li * wi + eps * pool;
                wealth[j] = lj * wj + (1.0 - eps) * pool;
            }
        }
        mcsCount++;
        updateObservables();
    }

    public void stepMultipleMCS(int steps) {
        for (int s = 0; s < steps; s++) {
            stepMCS();
        }
    }

    private void updateObservables() {
        double binWidth = MAX_WEALTH_BIN / NUM_BINS;
        int[] globalCounts = new int[NUM_BINS];
        int[] canonCounts = new int[NUM_BINS];

        for (int i = 0; i < numAgents; i++) {
            int bin = (int) (wealth[i] / binWidth);
            if (bin >= 0 && bin < NUM_BINS) {
                globalCounts[bin]++;
                if (i < subEnsembleSize) {
                    canonCounts[bin]++;
                }
            }
        }

        double shannonEntropy = 0.0;
        double te = getEconomicTemperature();
        double activeLambda = (regime == Regime.DRAGULESCU_YAKOVENKO) ? 0.0 : uniformLambda;
        double nu = (1.0 + 2.0 * activeLambda) / (1.0 - activeLambda);

        for (int k = 0; k < NUM_BINS; k++) {
            double probGlobal = (double) globalCounts[k] / numAgents;
            empiricalPdfGlobal[k] = probGlobal / binWidth;
            if (probGlobal > 0) {
                shannonEntropy -= probGlobal * Math.log(probGlobal);
            }

            double probCanon = (double) canonCounts[k] / subEnsembleSize;
            empiricalPdfCanonical[k] = probCanon / binWidth;

            double mCenter = (k + 0.5) * binWidth;
            if (regime == Regime.HETEROGENEOUS_PARETO) {
                theoreticalPdf[k] = Double.NaN;
            } else {
                double logPdf = nu * Math.log(nu / te) - logGamma(nu)
                        + (nu - 1.0) * Math.log(mCenter) - (nu * mCenter / te);
                theoreticalPdf[k] = Math.exp(logPdf);
            }
        }

        double gini = computeGini();

        if (entropyHistory.size() >= MAX_HISTORY) {
            entropyHistory.remove(0);
            giniHistory.remove(0);
        }
        entropyHistory.add(shannonEntropy);
        giniHistory.add(gini);

        double subWealth = 0.0;
        for (int i = 0; i < subEnsembleSize; i++) {
            subWealth += wealth[i];
        }
        lastSubWealth = subWealth;
        subSamples++;
        double delta = subWealth - subMean;
        subMean += delta / subSamples;
        double delta2 = subWealth - subMean;
        subM2 += delta * delta2;
    }

    private double computeGini() {
        double[] sorted = Arrays.copyOf(wealth, numAgents);
        Arrays.sort(sorted);
        double weightedSum = 0.0;
        double totalSum = 0.0;
        for (int i = 0; i < numAgents; i++) {
            weightedSum += (2.0 * (i + 1) - numAgents - 1.0) * sorted[i];
            totalSum += sorted[i];
        }
        return weightedSum / (numAgents * totalSum);
    }

    private static double logGamma(double z) {
        double[] c = {76.18009172947146, -86.50532032941677, 24.01409824083091,
                -1.231739572450155, 0.1208650973866179e-2, -0.5395239384953e-5};
        double x = z, y = z;
        double tmp = x + 5.5 - (x + 0.5) * Math.log(x + 5.5);
        double ser = 1.000000000190015;
        for (double val : c) {
            y += 1.0;
            ser += val / y;
        }
        return -tmp + Math.log(2.5066282746310005 * ser / x);
    }

    public void exportToCSV(File file) throws IOException {
        double binWidth = MAX_WEALTH_BIN / NUM_BINS;
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println("m_centro,P_microcanonica,P_canonica_sub,P_teorica,T_e,Gini,Entropia_S");
            double te = getEconomicTemperature();
            double g = giniHistory.isEmpty() ? 0.0 : giniHistory.get(giniHistory.size() - 1);
            double s = entropyHistory.isEmpty() ? 0.0 : entropyHistory.get(entropyHistory.size() - 1);
            for (int k = 0; k < NUM_BINS; k++) {
                double m = (k + 0.5) * binWidth;
                pw.printf("%.4f,%.6f,%.6f,%.6f,%.4f,%.4f,%.4f%n",
                        m, empiricalPdfGlobal[k], empiricalPdfCanonical[k], theoreticalPdf[k], te, g, s);
            }
        }
    }

    public int getNumAgents() { return numAgents; }
    public double getTotalWealth() { return initialTotalWealth; }
    public long getMcsCount() { return mcsCount; }
    public double[] getEmpiricalPdfGlobal() { return empiricalPdfGlobal; }
    public double[] getEmpiricalPdfCanonical() { return empiricalPdfCanonical; }
    public double[] getTheoreticalPdf() { return theoreticalPdf; }
    public List<Double> getEntropyHistory() { return entropyHistory; }
    public List<Double> getGiniHistory() { return giniHistory; }

    public double getEconomicTemperature() {
        double sum = 0.0;
        for (double w : wealth) sum += w;
        return sum / numAgents;
    }

    public double getTheoreticalMode() {
        if (regime != Regime.CHAKRABORTI_CHAKRABARTI) return 0.0;
        double te = getEconomicTemperature();
        return ((3.0 * uniformLambda) / (1.0 + 2.0 * uniformLambda)) * te;
    }

    public double getConservationError() {
        double sum = 0.0;
        for (double w : wealth) sum += w;
        return Math.abs(sum - initialTotalWealth) / initialTotalWealth;
    }

    public double getLastSubWealth() { return lastSubWealth; }

    public double getSubEnsembleRelativeFluctuation() {
        if (subSamples < 2 || subMean <= 0) return Double.NaN;
        double stdDev = Math.sqrt(subM2 / (subSamples - 1));
        return stdDev / subMean;
    }

    public int getSubEnsembleSize() { return subEnsembleSize; }
    public EnsembleMode getEnsembleMode() { return ensembleMode; }
    public void setEnsembleMode(EnsembleMode ensembleMode) { this.ensembleMode = ensembleMode; }

    public Regime getRegime() { return regime; }
    public void setRegime(Regime regime) {
        this.regime = regime;
        resetSubEnsembleStats();
    }

    public double getUniformLambda() { return uniformLambda; }
    public void setUniformLambda(double uniformLambda) {
        this.uniformLambda = uniformLambda;
        resetSubEnsembleStats();
    }
}